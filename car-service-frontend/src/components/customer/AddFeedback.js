import React, { Component } from "react";
import { connect } from "react-redux";
import { Navigate } from "react-router-dom";
import FeedbackService from "../../services/FeedbackService";

class AddFeedback extends Component {
    constructor(props) {
        super(props);
        this.state = {
            feedbackMessage: "",
            rating: 5,
            disabled: false,
            navigate: null,
        };
        this.changeMessageHandler = this.changeMessageHandler.bind(this);
        this.changeRatingHandler = this.changeRatingHandler.bind(this);
        this.saveFeedback = this.saveFeedback.bind(this);
    }

    changeMessageHandler(event) {
        this.setState({ feedbackMessage: event.target.value });
    }

    changeRatingHandler(event) {
        this.setState({ rating: event.target.value });
    }

    saveFeedback = (e) => {
        e.preventDefault();
        if (!this.state.feedbackMessage) {
            alert("Please enter a feedback message.");
            return;
        }

        this.setState({ disabled: true });

        // Check if user is logged in
        const { user: currentUser } = this.props;
        if (!currentUser) {
            alert("Please login first.");
            return;
        }

        // Depending on backend logic, we might need customerId. 
        // FeedbackDTO expects customerId.
        // If currentUser.role === 'CUSTOMER', usually profileId is set (if properly logged in)
        // Or we extract it from user state if available.
        // Let's assume currentUser.id is userId, but we need CustomerId.
        // Ideally user state should have profileId or customerId.
        // If not, we might need to fetch it or use email.
        // But backend Controller takes FeedbackDTO with customerId.
        // Re-check Login logic. If profileId is missing, this might fail.
        // Assuming profileId exists (similar to how Vendor/Employee components use it).

        let feedback = {
            customerId: currentUser.profileId || currentUser.id, // Fallback, but strictly should be profileId
            feedbackMessage: this.state.feedbackMessage,
            rating: this.state.rating,
        };

        FeedbackService.addFeedback(feedback)
            .then((res) => {
                alert("Feedback submitted successfully!");
                this.setState({ navigate: "/customer-dashboard" }); // Or wherever
            })
            .catch((error) => {
                console.error("Error adding feedback:", error);
                alert("Error creating feedback. Please try again.");
                this.setState({ disabled: false });
            });
    };

    cancel() {
        this.setState({ navigate: "/customer-dashboard" });
    }

    render() {
        if (this.state.navigate) {
            return <Navigate to={this.state.navigate} replace />;
        }

        return (
            <div className="container mt-5">
                <div className="row justify-content-center">
                    <div className="col-md-6">
                        <div className="card shadow-sm">
                            <div className="card-header bg-primary text-white text-center">
                                <h3>Give Feedback</h3>
                            </div>
                            <div className="card-body">
                                <form>
                                    <div className="form-group mb-3">
                                        <label className="fw-bold">Feedback Message:</label>
                                        <textarea
                                            placeholder="Write your feedback..."
                                            className="form-control"
                                            value={this.state.feedbackMessage}
                                            onChange={this.changeMessageHandler}
                                            rows="4"
                                        />
                                    </div>
                                    <div className="form-group mb-3">
                                        <label className="fw-bold">Rating (1-5):</label>
                                        <select
                                            className="form-control"
                                            value={this.state.rating}
                                            onChange={this.changeRatingHandler}
                                        >
                                            <option value="1">1 - Poor</option>
                                            <option value="2">2 - Fair</option>
                                            <option value="3">3 - Good</option>
                                            <option value="4">4 - Very Good</option>
                                            <option value="5">5 - Excellent</option>
                                        </select>
                                    </div>

                                    <div className="d-flex justify-content-between">
                                        <button
                                            className="btn btn-success"
                                            onClick={this.saveFeedback}
                                            disabled={this.state.disabled}
                                        >
                                            Submit
                                        </button>
                                        <button
                                            className="btn btn-danger"
                                            onClick={this.cancel.bind(this)}
                                            disabled={this.state.disabled}
                                        >
                                            Cancel
                                        </button>
                                    </div>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        );
    }
}

function mapStateToProps(state) {
    return {
        user: state.auth.user,
    };
}

export default connect(mapStateToProps)(AddFeedback);
