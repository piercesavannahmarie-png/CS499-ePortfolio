require('dotenv').config();

// ============================================================
// CS 499 DATABASE ENHANCEMENT
// Application configuration, API integration,
// authentication, and error handling.
// ============================================================

// Validate required authentication configuration.
if (!process.env.JWT_SECRET || !process.env.JWT_SECRET.trim()) {
    console.error(
        'Application startup failed: JWT_SECRET is not configured.'
    );
    process.exit(1);
}

const createError = require('http-errors');
const express = require('express');
const path = require('path');
const cookieParser = require('cookie-parser');
const logger = require('morgan');
const handlebars = require('hbs');
const passport = require('passport');

// Import application routes.
const indexRouter = require('./app_server/routes/index');
const usersRouter = require('./app_server/routes/users');
const travelRouter = require('./app_server/routes/travel');
const apiRouter = require('./app_api/routes/index');

// Initialize authentication.
require('./app_api/config/passport');

// Initialize the enhanced MongoDB database.
require('./app_api/models/db');

const app = express();

// ============================================================
// VIEW ENGINE CONFIGURATION
// ============================================================

app.set(
    'views',
    path.join(__dirname, 'app_server', 'views')
);

app.set('view engine', 'hbs');

handlebars.registerPartials(
    path.join(__dirname, 'app_server', 'views', 'partials')
);

// ============================================================
// APPLICATION MIDDLEWARE
// ============================================================

app.use(logger('dev'));
app.use(express.json());
app.use(express.urlencoded({ extended: false }));
app.use(cookieParser());

app.use(
    express.static(path.join(__dirname, 'public'))
);

app.use(passport.initialize());

// ============================================================
// CORS CONFIGURATION FOR ANGULAR ADMIN SPA
// ============================================================

app.use('/api', (req, res, next) => {
    res.header(
        'Access-Control-Allow-Origin',
        'http://localhost:4200'
    );

    res.header(
        'Access-Control-Allow-Headers',
        'Origin, X-Requested-With, Content-Type, Accept, Authorization'
    );

    res.header(
        'Access-Control-Allow-Methods',
        'GET, POST, PUT, OPTIONS'
    );

    // Allow Angular to access database pagination metadata.
    res.header(
        'Access-Control-Expose-Headers',
        'X-Total-Count, X-Page, X-Limit, X-Total-Pages'
    );

    // Handle CORS preflight requests.
    if (req.method === 'OPTIONS') {
        return res.sendStatus(204);
    }

    next();
});

// ============================================================
// APPLICATION ROUTES
// ============================================================

app.use('/', indexRouter);
app.use('/users', usersRouter);
app.use('/travel', travelRouter);
app.use('/api', apiRouter);

// ============================================================
// ERROR HANDLING
// ============================================================

// Handle authentication errors.
app.use((err, req, res, next) => {
    if (err.name === 'UnauthorizedError') {
        return res.status(401).json({
            message: 'Authentication required.'
        });
    }

    next(err);
});

// Return JSON for unmatched API routes.
app.use('/api', (req, res) => {
    return res.status(404).json({
        message: 'API endpoint not found.'
    });
});

// Handle API errors without exposing internal details.
app.use('/api', (err, req, res, next) => {
    if (res.headersSent) {
        return next(err);
    }

    const status = err.status || err.statusCode || 500;

    if (status >= 500) {
        console.error('API request failed:', err.message);
    }

    return res.status(status).json({
        message: status >= 500
            ? 'An unexpected server error occurred.'
            : 'Invalid API request.'
    });
});

// Catch unmatched customer-facing routes.
app.use((req, res, next) => {
    next(createError(404));
});

// Render customer-facing HTML error pages.
app.use((err, req, res, next) => {
    if (res.headersSent) {
        return next(err);
    }

    res.locals.message = err.message;

    res.locals.error =
        req.app.get('env') === 'development'
            ? err
            : {};

    res.status(err.status || 500);
    res.render('error');
});

module.exports = app;