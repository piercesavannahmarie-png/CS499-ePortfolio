const mongoose = require('mongoose');

// ============================================================
// CS 499 DATABASE ENHANCEMENT
// Database configuration, connection reliability,
// and graceful resource management.
// ============================================================

// Use a separate database to preserve the original
// CS 465 Travlr database.
const host = process.env.DB_HOST || '127.0.0.1';
const dbName = 'travlr_cs499';
const dbURI = `mongodb://${host}/${dbName}`;

let isShuttingDown = false;

// Monitor database connection events.
mongoose.connection.on('connected', () => {
    console.log(`Mongoose connected to database: ${dbName}`);
});

mongoose.connection.on('error', (err) => {
    console.error('Mongoose connection error:', err.message);
});

mongoose.connection.on('disconnected', () => {
    console.log('Mongoose disconnected');
});

// Establish the initial database connection.
const connect = async () => {
    try {
        await mongoose.connect(dbURI, {
            serverSelectionTimeoutMS: 5000,
            connectTimeoutMS: 10000
        });

    } catch (err) {
        console.error(
            'Unable to establish database connection:',
            err.message
        );

        process.exit(1);
    }
};

// Close the database connection before terminating
// the application.
const gracefulShutdown = async (message, signal) => {
    if (isShuttingDown) {
        return;
    }

    isShuttingDown = true;

    try {
        await mongoose.connection.close();

        console.log(
            `Mongoose disconnected through ${message}`
        );

        // Allow nodemon to restart the application.
        if (signal === 'SIGUSR2') {
            process.kill(process.pid, 'SIGUSR2');
            return;
        }

        process.exit(0);

    } catch (err) {
        console.error(
            'Database shutdown failed:',
            err.message
        );

        process.exit(1);
    }
};

// Handle application termination.
process.once('SIGINT', () => {
    gracefulShutdown('application termination');
});

// Handle container or operating system termination.
process.once('SIGTERM', () => {
    gracefulShutdown('application shutdown');
});

// Handle nodemon restarts.
process.once('SIGUSR2', () => {
    gracefulShutdown('nodemon restart', 'SIGUSR2');
});

// Register the enhanced database schema.
require('./travlr');

// Establish the database connection.
connect();

module.exports = mongoose;