import React, { Component } from 'react';
import { connect } from 'react-redux';
import FeedbackService from '../../services/FeedbackService';

class FeedbackComponent extends Component {
  constructor(props) {
    super(props);
    this.state = {
      feedbacks: [],
      error: null
    };
  }

  componentDidMount() {
    FeedbackService.getAllFeedbacks()
      .then((res) => {
        const data = res.data.data || res.data;
        this.setState({ feedbacks: data });
      })
      .catch((err) => {
        console.error("Error fetching feedbacks:", err);
        this.setState({ error: "Failed to load feedbacks." });
      });
  }

  renderStarRating(rating) {
    const stars = [];
    for (let i = 1; i <= 5; i++) {
      if (i <= rating) {
        stars.push(<i key={i} className="bi bi-star-fill text-warning"></i>);
      } else {
        stars.push(<i key={i} className="bi bi-star text-muted"></i>);
      }
    }
    return stars;
  }

  render() {
    return (
      <div className="container mt-5">
        <h2 className="text-center mb-4">Customer Feedback</h2>

        {/* Stats Summary */}
        {this.state.feedbacks.length > 0 && (
          <div className="row mb-4">
            <div className="col-md-6">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="card-title text-muted">Total Feedback</h5>
                  <h3 className="fw-bold">{this.state.feedbacks.length}</h3>
                </div>
              </div>
            </div>
            <div className="col-md-6">
              <div className="card bg-light">
                <div className="card-body text-center">
                  <h5 className="card-title text-muted">Average Rating</h5>
                  <h3 className="fw-bold text-warning">
                    {this.state.feedbacks.length > 0
                      ? (this.state.feedbacks.reduce((acc, curr) => acc + curr.rating, 0) / this.state.feedbacks.length).toFixed(1)
                      : 0} / 5
                  </h3>
                </div>
              </div>
            </div>
          </div>
        )}

        {this.state.error && <div className="alert alert-danger">{this.state.error}</div>}

        {this.state.feedbacks.length === 0 ? (
          <div className="text-center alert alert-info">No feedback available yet.</div>
        ) : (
          <div className="row">
            {this.state.feedbacks.map(fb => (
              <div className="col-md-6 mb-4" key={fb.id}>
                <div className="card shadow-sm h-100">
                  <div className="card-body">
                    <h5 className="card-title fw-bold">Customer: {fb.customerName}</h5>
                    <div className="mb-2">
                      {this.renderStarRating(fb.rating)}
                    </div>
                    <p className="card-text text-muted">"{fb.feedbackMessage}"</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    );
  }
}

export default connect()(FeedbackComponent);
