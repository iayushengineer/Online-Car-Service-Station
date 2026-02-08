import React from "react";
import { Link } from "react-router-dom";

export function AdminHome(props) {
  return (
    <div className="container mt-5">
      <div className="jumbotron p-5 bg-light rounded shadow-sm text-center">
        <h1 className="display-4 text-danger fw-bold">Admin Dashboard</h1>
        <p className="lead">Oversee platform operations, manage vendors, and track services.</p>
        <hr className="my-4" />

        <div className="row justify-content-center gap-4">

          {/* Vendors Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-shop text-primary display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Vendors</h5>
                <p className="card-text text-muted">Approve and manage service providers.</p>
                <Link to="/vendor-mgmt" className="btn btn-outline-primary w-100 stretched-link">
                  Manage Vendors
                </Link>
              </div>
            </div>
          </div>

          {/* Packages Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-box-seam text-success display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Packages</h5>
                <p className="card-text text-muted">Configure service packages and pricing.</p>
                <Link to="/service-package" className="btn btn-outline-success w-100 stretched-link">
                  Manage Packages
                </Link>
              </div>
            </div>
          </div>

          {/* Services Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-gear-wide-connected text-warning display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Services</h5>
                <p className="card-text text-muted">Monitor all service requests.</p>
                <Link to="/employee/service-mgmt" className="btn btn-outline-warning w-100 stretched-link">
                  View All Services
                </Link>
              </div>
            </div>
          </div>

          {/* All Employees Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-people text-secondary display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Employees</h5>
                <p className="card-text text-muted">View all employees across vendors.</p>
                <Link to="/admin/all-employees" className="btn btn-outline-secondary w-100 stretched-link">
                  View All Employees
                </Link>
              </div>
            </div>
          </div>

          {/* All Customers Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-person-lines-fill text-dark display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Customers</h5>
                <p className="card-text text-muted">View all registered customers.</p>
                <Link to="/admin/all-customers" className="btn btn-outline-dark w-100 stretched-link">
                  View All Customers
                </Link>
              </div>
            </div>
          </div>

          {/* Feedback Card */}
          <div className="col-md-3">
            <div className="card h-100 shadow border-0 hover-card">
              <div className="card-body text-center">
                <div className="mb-3">
                  <i className="bi bi-chat-quote-fill text-info display-4"></i>
                </div>
                <h5 className="card-title fw-bold">Feedback</h5>
                <p className="card-text text-muted">Review customer feedback.</p>
                <Link to="/admin/feedback" className="btn btn-outline-info w-100 stretched-link">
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
