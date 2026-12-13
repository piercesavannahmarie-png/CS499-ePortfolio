const sanitizeHtml = require("sanitize-html");

const tripsEndpoint = "http://localhost:3000/api/trips";

const options = {
    method: "GET",
    headers: {
        Accept: "application/json",
    },
};

// Sanitize trip descriptions while preserving safe HTML formatting.
const sanitizeDescription = (description) => {
    return sanitizeHtml(
        typeof description === "string" ? description : "",
        {
            allowedTags: [
                "p", "br", "b", "strong", "i", "em",
                "ul", "ol", "li", "blockquote"
            ],
            allowedAttributes: {},
            disallowedTagsMode: "discard"
        }
    );
};

// Retrieve trip records and safely render the travel page.
const travel = async function (req, res, next) {
    try {
        const response = await fetch(tripsEndpoint, options);

        if (!response.ok) {
            throw new Error("Trip API request failed.");
        }

        const json = await response.json();

        let message = null;
        let trips = [];

        if (!Array.isArray(json)) {
            message = "API Lookup error";
        } else if (!json.length) {
            message = "No trips exist in our database!";
        } else {
            // Sanitize descriptions before rendering raw HTML.
            trips = json.map((trip) => ({
                ...trip,
                description: sanitizeDescription(trip.description)
            }));
        }

        res.render("travel", {
            title: "Travlr Getaways",
            trips: trips,
            message: message
        });

    } catch (err) {
        console.error("Travel controller error:", err.message);

        res.status(500).send(
            "Unable to retrieve travel information."
        );
    }
};

module.exports = {
    travel,
};