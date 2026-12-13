const express = require('express');
const router = express.Router();

// Import controllers
const tripsController = require('../controllers/trips');
const authController = require('../controllers/authentication');

// Enable JSON Web Tokens
const jwt = require('jsonwebtoken');

// Authenticate JWT for protected operations.
function authenticateJWT(req, res, next) {
    const authHeader = req.headers['authorization'];

    if (authHeader == null) {
        console.log('Auth Header Required but NOT PRESENT!');
        return res.sendStatus(401);
    }

    const headers = authHeader.split(' ');

    if (headers.length !== 2 || headers[0] !== 'Bearer') {
        console.log('Invalid Authorization Header');
        return res.sendStatus(401);
    }

    const token = headers[1];

    if (!token) {
        console.log('Null Bearer Token');
        return res.sendStatus(401);
    }

    try {
        const verified = jwt.verify(
            token,
            process.env.JWT_SECRET
        );

        req.auth = verified;
        next();

    } catch (err) {
        console.log('Token Validation Error!');
        return res.sendStatus(401);
    }
}

// ======================================================
// Authentication Routes
// ======================================================

router
    .route('/register')
    .post(authController.register);

router
    .route('/login')
    .post(authController.login);

// ======================================================
// CS 499 Database Enhancement
// Advanced queries and statistical reporting.
// ======================================================

// GET: Retrieve trips with optional search, filtering,
// sorting, and pagination.
//
// POST: Add a new trip (authentication required).

router
    .route('/trips')
    .get(tripsController.tripsList)
    .post(authenticateJWT, tripsController.tripsAddTrip);

// GET: Generate statistical reports using MongoDB
// aggregation pipelines.
//
// This route must appear before /trips/:tripCode.

router
    .route('/trips/stats')
    .get(tripsController.tripsStats);

// GET: Find a trip by code.
//
// PUT: Update an existing trip (authentication required).

router
    .route('/trips/:tripCode')
    .get(tripsController.tripsFindByCode)
    .put(authenticateJWT, tripsController.tripsUpdateTrip);

module.exports = router;