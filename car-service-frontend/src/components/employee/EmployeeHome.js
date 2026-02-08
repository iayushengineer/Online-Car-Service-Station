import React from "react";
import { Link } from "react-router-dom";

export function EmployeeHome(props) {
  return (
    <div className="container mt-5">
      <div className="jumbotron p-5 bg-light rounded shadow-sm text-center">
        <h1 className="display-4 text-info fw-bold">Employee Dashboard</h1>
        <p className="lead">Manage customers and service requests efficiently.</p>
        <hr className="my-4" />

        <div className="row justify-content-center gap-4">
          <div className="col-md-5">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-person-badge-fill text-success display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Customers</h5>
                <p className="card-text text-muted">View and manage customer details.</p>
                <Link to="/employee/customer-mgmt" className="btn btn-outline-success w-100 stretched-link">
                  Manage Customers
                </Link>
              </div>
            </div>
          </div>

          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-tools text-warning display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Services</h5>
                <p className="card-text text-muted">Process and update service requests.</p>
                <Link to="/employee/service-mgmt" className="btn btn-outline-warning w-100 stretched-link">
                  Manage Services
                </Link>
              </div>
            </div>
          </div>

          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-chat-square-quote-fill text-info display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Feedback</h5>
                <p className="card-text text-muted">Check customer reviews.</p>
                <Link to="/employee/feedback" className="btn btn-outline-info w-100 stretched-link">
                  View Feedback
                </Link>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
