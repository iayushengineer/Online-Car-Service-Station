import React from 'react';
import { Link } from 'react-router-dom';
import { connect } from 'react-redux';

export function CustomerHome(props) {
  const { user } = props;

  return (
    <div className="container mt-5">
      <div className="jumbotron p-5 bg-light rounded shadow-sm text-center">
        <h1 className="display-4 text-primary fw-bold">Customer Dashboard</h1>
        <p className="lead">My Car Service Portal</p>
        <hr className="my-4" />

        <div className="row justify-content-center gap-4">

          {/* Services Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-tools text-warning display-4"></i>
                </div>
                <h5 className="card-title fw-bold">My Services</h5>
                <p className="card-text text-muted">View service history and status.</p>
                <Link to="/service-list" className="btn btn-outline-warning w-100 stretched-link">
                  View Services
                </Link>
              </div>
            </div>
          </div>

          {/* Book Service Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-calendar-plus text-success display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Book Service</h5>
                <p className="card-text text-muted">Schedule a new car service.</p>
                <Link to="/book-service" className="btn btn-outline-success w-100 stretched-link">
                  Book Now
                </Link>
              </div>
            </div>
          </div>

          {/* Feedback Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-chat-heart text-danger display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Feedback</h5>
                <p className="card-text text-muted">Share your experience with us.</p>
                <Link to="/add-feedback" className="btn btn-outline-danger w-100 stretched-link">
                  Give Feedback
                </Link>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>
  );
}

function mapStateToProps(state) {
  return {
    user: state.auth.user,
  };
}

export default connect(mapStateToProps)(CustomerHome);
