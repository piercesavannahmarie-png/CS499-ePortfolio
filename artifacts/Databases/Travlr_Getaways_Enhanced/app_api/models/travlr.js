const mongoose = require('mongoose');

// CS 499 Database Enhancement
// Enhanced schema with validation, normalization,
// database indexes, and automatic timestamps.

const tripSchema = new mongoose.Schema({

    code: {
        type: String,
        required: [true, 'Trip code is required.'],
        unique: true,
        uppercase: true,
        trim: true,
        maxlength: [30, 'Trip code cannot exceed 30 characters.'],
        match: [
            /^[A-Z0-9-]+$/,
            'Trip code must contain only letters, numbers, or hyphens.'
        ]
    },

    name: {
        type: String,
        required: [true, 'Trip name is required.'],
        trim: true,
        maxlength: [150, 'Trip name cannot exceed 150 characters.'],
        index: true
    },

    length: {
        type: String,
        required: [true, 'Trip length is required.'],
        trim: true,
        maxlength: [100, 'Trip length cannot exceed 100 characters.']
    },

    start: {
        type: Date,
        required: [true, 'Start date is required.'],
        index: true
    },

    resort: {
        type: String,
        required: [true, 'Resort name is required.'],
        trim: true,
        maxlength: [200, 'Resort name cannot exceed 200 characters.']
    },

    perPerson: {
        type: Number,
        required: [true, 'Price per person is required.'],
        min: [0, 'Price cannot be negative.'],
        max: [1000000, 'Price cannot exceed $1,000,000.'],
        validate: {
            validator: function(value) {
                return Number.isFinite(value);
            },
            message: 'Price must be a valid finite number.'
        },
        index: true
    },

    image: {
        type: String,
        required: [true, 'Trip image is required.'],
        trim: true,
        maxlength: [255, 'Image name cannot exceed 255 characters.']
    },

    description: {
        type: String,
        required: [true, 'Trip description is required.'],
        trim: true,
        maxlength: [10000, 'Description cannot exceed 10,000 characters.']
    }

}, {
    timestamps: true
});

// Compound indexes for common database queries.

// Supports filtering by resort and sorting by price.
tripSchema.index({
    resort: 1,
    perPerson: 1
});

// Supports filtering by start date and price.
tripSchema.index({
    start: 1,
    perPerson: 1
});

// Register the Mongoose model.
const Trip = mongoose.model('trips', tripSchema);

module.exports = Trip;
