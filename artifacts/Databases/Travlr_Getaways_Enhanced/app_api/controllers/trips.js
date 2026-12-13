const Model = require('../models/travlr');
const sanitizeHtml = require('sanitize-html');

// ============================================================
// SECURITY AND INPUT VALIDATION HELPERS
// ============================================================

// Sanitize HTML descriptions while preserving safe formatting.
const sanitizeDescription = (description) => {
    return sanitizeHtml(description, {
        allowedTags: [
            'p', 'br', 'b', 'strong', 'i', 'em',
            'ul', 'ol', 'li', 'blockquote'
        ],
        allowedAttributes: {},
        disallowedTagsMode: 'discard'
    });
};

// Escape regular expression characters in search input.
const escapeRegex = (value) => {
    return value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
};

// Create a standardized bad request error.
const badRequest = (message) => {
    const error = new Error(message);
    error.statusCode = 400;
    return error;
};

// Validate text-based query parameters.
const validateText = (value, field) => {
    if (typeof value !== 'string') {
        throw badRequest(`${field} must be a string.`);
    }

    const cleaned = value.trim();

    if (!cleaned || cleaned.length > 100) {
        throw badRequest(
            `${field} must contain between 1 and 100 characters.`
        );
    }

    return cleaned;
};

// Validate numeric price values.
const validatePrice = (value, field) => {
    if (
        typeof value !== 'string' ||
        !/^\d+(\.\d{1,2})?$/.test(value.trim())
    ) {
        throw badRequest(`${field} must be a valid price.`);
    }

    const price = Number(value);

    if (!Number.isFinite(price) || price < 0 || price > 1000000) {
        throw badRequest(
            `${field} must be between 0 and 1000000.`
        );
    }

    return price;
};

// Validate pagination parameters.
const validateInteger = (value, field, maximum) => {
    if (typeof value !== 'string' || !/^\d+$/.test(value)) {
        throw badRequest(`${field} must be a positive integer.`);
    }

    const number = Number(value);

    if (
        !Number.isSafeInteger(number) ||
        number < 1 ||
        number > maximum
    ) {
        throw badRequest(
            `${field} must be between 1 and ${maximum}.`
        );
    }

    return number;
};

// Validate and normalize trip codes.
const validateTripCode = (value) => {
    if (typeof value !== 'string') {
        throw badRequest('Invalid trip code.');
    }

    const code = value.trim().toUpperCase();

    if (!/^[A-Z0-9-]{1,30}$/.test(code)) {
        throw badRequest('Invalid trip code.');
    }

    return code;
};

// Provide consistent error responses without exposing
// internal database information to the client.
const handleError = (res, err) => {
    if (err.statusCode === 400) {
        return res.status(400).json({
            message: err.message
        });
    }

    if (err.code === 11000) {
        return res.status(409).json({
            message: 'A trip with this code already exists.'
        });
    }

    if (err.name === 'ValidationError') {
        return res.status(400).json({
            message: 'Trip validation failed.',
            errors: Object.values(err.errors).map(
                error => error.message
            )
        });
    }

    if (err.name === 'CastError') {
        return res.status(400).json({
            message: 'Invalid data type supplied.'
        });
    }

    console.error('Trip database operation failed:', err);

    return res.status(500).json({
        message: 'An unexpected database error occurred.'
    });
};

// Restrict writable fields, validate input, and sanitize
// HTML descriptions before saving records to MongoDB.
const getTripFields = (body) => {
    if (!body || typeof body !== 'object' || Array.isArray(body)) {
        throw badRequest('A valid trip object is required.');
    }

    const allowedFields = [
        'code',
        'name',
        'length',
        'start',
        'resort',
        'perPerson',
        'image',
        'description'
    ];

    const trip = {};

    for (const field of allowedFields) {
        if (Object.prototype.hasOwnProperty.call(body, field)) {
            const value = body[field];

            if (field === 'perPerson') {
                if (
                    typeof value !== 'number' &&
                    typeof value !== 'string'
                ) {
                    throw badRequest('Price must be numeric.');
                }

                trip[field] = validatePrice(
                    String(value),
                    'Price'
                );

            } else {
                if (typeof value !== 'string') {
                    throw badRequest(
                        `${field} must be a string.`
                    );
                }

                // Sanitize descriptions before database storage.
                if (field === 'description') {
                    const cleaned = sanitizeDescription(value).trim();

                    if (!cleaned) {
                        throw badRequest(
                            'A valid trip description is required.'
                        );
                    }

                    trip[field] = cleaned;

                } else {
                    trip[field] = value;
                }
            }
        }
    }

    return trip;
};

// ============================================================
// GET /api/trips
// Retrieve trips with optional search, filtering,
// sorting, and pagination.
// ============================================================

const tripsList = async (req, res) => {
    try {
        const filter = {};

        const allowedParameters = [
            'search',
            'resort',
            'minPrice',
            'maxPrice',
            'sort',
            'page',
            'limit'
        ];

        // Reject unsupported query parameters.
        for (const key of Object.keys(req.query)) {
            if (!allowedParameters.includes(key)) {
                throw badRequest(
                    `Unsupported query parameter: ${key}`
                );
            }
        }

        // Search trip names, codes, and resorts.
        if (req.query.search !== undefined) {
            const search = validateText(
                req.query.search,
                'Search'
            );

            const pattern = escapeRegex(search);

            filter.$or = [
                {
                    name: {
                        $regex: pattern,
                        $options: 'i'
                    }
                },
                {
                    code: {
                        $regex: pattern,
                        $options: 'i'
                    }
                },
                {
                    resort: {
                        $regex: pattern,
                        $options: 'i'
                    }
                }
            ];
        }

        // Filter by resort.
        if (req.query.resort !== undefined) {
            const resort = validateText(
                req.query.resort,
                'Resort'
            );

            filter.resort = {
                $regex: escapeRegex(resort),
                $options: 'i'
            };
        }

        // Filter by minimum and maximum price.
        if (
            req.query.minPrice !== undefined ||
            req.query.maxPrice !== undefined
        ) {
            filter.perPerson = {};

            if (req.query.minPrice !== undefined) {
                filter.perPerson.$gte = validatePrice(
                    req.query.minPrice,
                    'Minimum price'
                );
            }

            if (req.query.maxPrice !== undefined) {
                filter.perPerson.$lte = validatePrice(
                    req.query.maxPrice,
                    'Maximum price'
                );
            }

            if (
                filter.perPerson.$gte !== undefined &&
                filter.perPerson.$lte !== undefined &&
                filter.perPerson.$gte > filter.perPerson.$lte
            ) {
                throw badRequest(
                    'Minimum price cannot exceed maximum price.'
                );
            }
        }

        // Define supported sorting options.
        const sortOptions = {
            priceAsc: { perPerson: 1, _id: 1 },
            priceDesc: { perPerson: -1, _id: 1 },
            nameAsc: { name: 1, _id: 1 },
            nameDesc: { name: -1, _id: 1 },
            dateAsc: { start: 1, _id: 1 },
            dateDesc: { start: -1, _id: 1 }
        };

        let sort = null;

        if (req.query.sort !== undefined) {
            if (
                typeof req.query.sort !== 'string' ||
                !Object.prototype.hasOwnProperty.call(
                    sortOptions,
                    req.query.sort
                )
            ) {
                throw badRequest('Invalid sorting option.');
            }

            sort = sortOptions[req.query.sort];
        }

        let query = Model.find(filter);

        if (sort) {
            query = query.sort(sort);
        }

        // Apply optional pagination.
        if (
            req.query.page !== undefined ||
            req.query.limit !== undefined
        ) {
            const page = req.query.page !== undefined
                ? validateInteger(req.query.page, 'Page', 10000)
                : 1;

            const limit = req.query.limit !== undefined
                ? validateInteger(req.query.limit, 'Limit', 100)
                : 10;

            const total = await Model.countDocuments(filter);

            // Ensure consistent ordering across pages.
            if (!sort) {
                query = query.sort({ code: 1, _id: 1 });
            }

            query = query
                .skip((page - 1) * limit)
                .limit(limit);

            // Include pagination metadata in response headers.
            res.set('X-Total-Count', String(total));
            res.set('X-Page', String(page));
            res.set('X-Limit', String(limit));
            res.set(
                'X-Total-Pages',
                String(Math.ceil(total / limit))
            );
        }

        // Return plain JavaScript objects for read-only operations.
        const trips = await query.lean().exec();

        return res.status(200).json(trips);

    } catch (err) {
        return handleError(res, err);
    }
};

// ============================================================
// GET /api/trips/:tripCode
// Retrieve a trip using its unique trip code.
// ============================================================

const tripsFindByCode = async (req, res) => {
    try {
        const code = validateTripCode(req.params.tripCode);

        const trips = await Model.find({
            code: code
        }).lean().exec();

        return res.status(200).json(trips);

    } catch (err) {
        return handleError(res, err);
    }
};

// ============================================================
// POST /api/trips
// Create a new validated and sanitized trip record.
// JWT authentication is enforced by the API router.
// ============================================================

const tripsAddTrip = async (req, res) => {
    try {
        const tripData = getTripFields(req.body);

        const newTrip = new Model(tripData);

        const savedTrip = await newTrip.save();

        return res.status(201).json(savedTrip);

    } catch (err) {
        return handleError(res, err);
    }
};

// ============================================================
// PUT /api/trips/:tripCode
// Update an existing trip using validated and sanitized input.
// JWT authentication is enforced by the API router.
// ============================================================

const tripsUpdateTrip = async (req, res) => {
    try {
        const code = validateTripCode(req.params.tripCode);

        const tripData = getTripFields(req.body);

        if (Object.keys(tripData).length === 0) {
            throw badRequest(
                'No valid trip fields were provided.'
            );
        }

        const updatedTrip = await Model.findOneAndUpdate(
            { code: code },
            { $set: tripData },
            {
                new: true,
                runValidators: true
            }
        ).exec();

        if (!updatedTrip) {
            return res.status(404).json({
                message: 'Trip not found.'
            });
        }

        return res.status(200).json(updatedTrip);

    } catch (err) {
        return handleError(res, err);
    }
};

// ============================================================
// GET /api/trips/stats
// Generate database statistics using MongoDB aggregation.
// ============================================================

const tripsStats = async (req, res) => {
    try {
        const results = await Model.aggregate([
            {
                $facet: {

                    // Calculate overall trip statistics.
                    overview: [
                        {
                            $group: {
                                _id: null,
                                totalTrips: { $sum: 1 },
                                averagePrice: { $avg: '$perPerson' },
                                minimumPrice: { $min: '$perPerson' },
                                maximumPrice: { $max: '$perPerson' }
                            }
                        },
                        {
                            $project: {
                                _id: 0,
                                totalTrips: 1,
                                averagePrice: {
                                    $round: ['$averagePrice', 2]
                                },
                                minimumPrice: 1,
                                maximumPrice: 1
                            }
                        }
                    ],

                    // Calculate statistics grouped by resort.
                    byResort: [
                        {
                            $group: {
                                _id: '$resort',
                                tripCount: { $sum: 1 },
                                averagePrice: { $avg: '$perPerson' },
                                minimumPrice: { $min: '$perPerson' },
                                maximumPrice: { $max: '$perPerson' }
                            }
                        },
                        {
                            $project: {
                                _id: 0,
                                resort: '$_id',
                                tripCount: 1,
                                averagePrice: {
                                    $round: ['$averagePrice', 2]
                                },
                                minimumPrice: 1,
                                maximumPrice: 1
                            }
                        },
                        {
                            $sort: {
                                tripCount: -1,
                                resort: 1
                            }
                        }
                    ],

                    // Group trips into price ranges.
                    priceRanges: [
                        {
                            $bucket: {
                                groupBy: '$perPerson',
                                boundaries: [
                                    0,
                                    500,
                                    1000,
                                    1500,
                                    2000
                                ],
                                default: '2000+',
                                output: {
                                    tripCount: { $sum: 1 }
                                }
                            }
                        }
                    ]
                }
            }
        ]).exec();

        const stats = results[0] || {};

        return res.status(200).json({
            overview: stats.overview?.[0] || {
                totalTrips: 0,
                averagePrice: null,
                minimumPrice: null,
                maximumPrice: null
            },
            byResort: stats.byResort || [],
            priceRanges: stats.priceRanges || []
        });

    } catch (err) {
        return handleError(res, err);
    }
};

// Export controller functions for use by the API router.
module.exports = {
    tripsList,
    tripsFindByCode,
    tripsAddTrip,
    tripsUpdateTrip,
    tripsStats
};