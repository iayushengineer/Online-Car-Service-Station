import React from "react";
import { Link } from "react-router-dom";

export function VendorHome(props) {
  return (
    <div className="container mt-5">
      <div className="jumbotron p-5 bg-light rounded shadow-sm text-center">
        <h1 className="display-4 text-primary fw-bold">Vendor Dashboard</h1>
        <p className="lead">Manage your employees, customers, and operations efficiently.</p>
        <hr className="my-4" />

        <div className="row justify-content-center gap-4">
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-people-fill text-primary display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Employees</h5>
                <p className="card-text text-muted">View, add, and manage your employees.</p>
                <Link to="/vendor/employee-mgmt" className="btn btn-outline-primary w-100 stretched-link">
                  Manage Employees
                </Link>
              </div>
            </div>
          </div>

          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-person-badge-fill text-success display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Customers</h5>
                <p className="card-text text-muted">View customer details and history.</p>
                <Link to="/vendor/customer-mgmt" className="btn btn-outline-success w-100 stretched-link">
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
                <p className="card-text text-muted">View and manage service requests.</p>
                <Link to="/vendor/service-mgmt" className="btn btn-outline-warning w-100 stretched-link">
                  Manage Services
                </Link>
              </div>
            </div>
          </div>

          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-chat-quote-fill text-info display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Feedback</h5>
                <p className="card-text text-muted">View customer feedback.</p>
                <Link to="/vendor/feedback" className="btn btn-outline-info w-100 stretched-link">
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
