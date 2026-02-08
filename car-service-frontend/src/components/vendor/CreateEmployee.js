import React, { Component } from 'react'
import { connect } from 'react-redux';
import { Navigate, useParams, useSearchParams } from "react-router-dom";
import EmployeeService from '../../services/EmployeeService';
import AdminService from '../../services/AdminService';

class CreateEmployee extends Component {
  constructor(props) {
    super(props)
    this.state = {
      // step 2
      id: this.props.params.id,
      name: "",
      email: "",
      password: "",
      contact: "",
      address: "",
      birthdate: "",
      vendorid: "",
      disabled: false,
      vendors: [], // List of vendors for Admin dropdown
      navigate: null
    };
    this.changeNameHandler = this.changeNameHandler.bind(this);
    this.changeEmailHandler = this.changeEmailHandler.bind(this);
    this.changePasswordHandler = this.changePasswordHandler.bind(this);
    this.changeContactHandler = this.changeContactHandler.bind(this);
    this.changeAddressHandler = this.changeAddressHandler.bind(this);
    this.changeBirthdateHandler = this.changeBirthdateHandler.bind(this);
    this.changeVendoridHandler = this.changeVendoridHandler.bind(this);
    this.saveOrUpdateEmployee = this.saveOrUpdateEmployee.bind(this);
  }

  // step 3
  componentDidMount() {
    const { user: currentUser } = this.props;

    // If Admin, fetch vendors
    if (currentUser.role === "ADMIN") {
      AdminService.getVendors().then(res => {
        this.setState({ vendors: res.data.data || res.data });
      });
      // Check for vendorId in query params
      const vendorIdParam = this.props.searchParams.get("vendorId");
      if (vendorIdParam) {
        this.setState({ vendorid: vendorIdParam });
      }
    }

    // step 4
    if (this.state.id === "_add") {
      if (currentUser.role === "VENDOR") {
        this.setState({ vendorid: currentUser.profileId });
      }
      return;
    } else {
      EmployeeService.getEmployeeById(this.state.id).then((res) => {
        let employee = res.data.data;
        this.setState({
          name: employee.name,
          email: employee.email,
          password: "", // Password not sent from backend for security
          contact: employee.contact,
          address: employee.address,
          birthdate: employee.birthDate,
          vendor_id: employee.vendorId,
        });
      });
    }
  }
  saveOrUpdateEmployee = (e) => {
    const { user: currentUser } = this.props;
    e.preventDefault();

    // Add validation
    if (!this.state.name || !this.state.email || !this.state.password || !this.state.contact || !this.state.address || !this.state.birthdate) {
      alert("Please fill in all fields");
      return;
    }

    this.setState({ disabled: true });

    let employee = {
      name: this.state.name,
      email: this.state.email,
      password: this.state.password,
      contact: this.state.contact,
      address: this.state.address,
      birthDate: this.state.birthdate,
      birthDate: this.state.birthdate,
      vendorId: currentUser.role === "ADMIN" ? this.state.vendorid : currentUser.profileId,
    };

    // Helper to determine where to navigate back
    const getNavigatePath = () => {
      const vendorIdParam = this.props.searchParams.get("vendorId");
      if (vendorIdParam && currentUser.role === "ADMIN") {
        return `/admin/vendor-employees/${vendorIdParam}`;
      } else if (currentUser.role === "ADMIN") {
        return "/vendor-mgmt"; // Fallback for admin
      }
      return "/vendor/employee-mgmt";
    };

    if (this.state.id === "_add") {
      EmployeeService.createEmployee(employee)
        .then((res) => {
          this.setState({ navigate: getNavigatePath() });
        })
        .catch((error) => {
          console.error("Error creating employee:", error);
          alert("Error creating employee. Please try again.");
          this.setState({ disabled: false });
        });
    } else {
      EmployeeService.updateEmployee(employee, this.state.id)
        .then((res) => {
          this.setState({ navigate: getNavigatePath() });
        })
        .catch((error) => {
          console.error("Error updating employee:", error);
          alert("Error updating employee. Please try again.");
          this.setState({ disabled: false });
        });
    }
  };

  changeNameHandler = (event) => {
    this.setState({ name: event.target.value });
  };

  changeEmailHandler = (event) => {
    this.setState({ email: event.target.value });
  };
  changePasswordHandler = (event) => {
    this.setState({ password: event.target.value });
  };
  changeContactHandler = (event) => {
    this.setState({ contact: event.target.value });
  };
  changeAddressHandler = (event) => {
    this.setState({ address: event.target.value });
  };
  changeBirthdateHandler = (event) => {
    this.setState({ birthdate: event.target.value });
  };
  changeVendoridHandler = (event) => {
    this.setState({ vendorid: event.target.value });
  };

  cancel() {
    const { user: currentUser } = this.props;
    const vendorIdParam = this.props.searchParams.get("vendorId");

    if (vendorIdParam && currentUser.role === "ADMIN") {
      this.setState({ navigate: `/admin/vendor-employees/${vendorIdParam}` });
    } else if (currentUser.role === "ADMIN") {
      this.setState({ navigate: "/vendor-mgmt" });
    } else {
      this.setState({ navigate: "/vendor/employee-mgmt" });
    }
  }

  getTitle() {
    if (this.state.id === "_add") {
      return <h3 className="text-center">Add Employee</h3>;
    } else {
      return <h3 className="text-center">Update Employee</h3>;
    }
  }
  render() {
    if (this.state.navigate) {
      return <Navigate to={this.state.navigate} replace />;
    }

    const { user: currentUser } = this.props
    return (
      <div>
        <br></br>
        <div className="container">
          <div className="row">
            <div className="card col-md-6 offset-md-3 offset-md-3">
              {this.getTitle()}
              <div className="card-body">
                <form>
                  <div className="form-group">
                    <label> Name: </label>
                    <input
                      placeholder="Name"
                      name="name"
                      className="form-control"
                      value={this.state.name}
                      onChange={this.changeNameHandler}
                    />
                  </div>
                  <div className="form-group">
                    <label> Email: </label>
                    <input
                      placeholder="Email"
                      name="email"
                      className="form-control email"
                      value={this.state.email}
                      onChange={this.changeEmailHandler}
                    />
                  </div>
                  <div className="form-group">
                    <label> Password: </label>
                    <input
                      placeholder="Password"
                      type="password"
                      name="password"
                      className="form-control"
                      value={this.state.password}
                      onChange={this.changePasswordHandler}
                    />
                  </div>

                  <div className="form-group">
                    <label> Contact: </label>
                    <input
                      placeholder="Contact"
                      name="contact"
                      className="form-control"
                      value={this.state.contact}
                      onChange={this.changeContactHandler}
                    />
                  </div>

                  <div className="form-group">
                    <label> Address: </label>
                    <textarea
                      placeholder="Address"
                      name="address"
                      className="form-control"
                      value={this.state.address}
                      onChange={this.changeAddressHandler}
                    />
                  </div>

                  <div className="form-group">
                    <label> BirthDate: </label>
                    <input
                      placeholder="BirthDate"
                      type="date"
                      data-date=""
                      data-date-format="YYYY MM DD"
                      name="date"
                      className="form-control"
                      value={this.state.birthdate}
                      onChange={this.changeBirthdateHandler}
                    />
                  </div>

                  <div className="form-group">
                    <label> Vendor </label>
                    {currentUser.role === "ADMIN" ? (
                      <select
                        className="form-control"
                        value={this.state.vendorid}
                        onChange={this.changeVendoridHandler}
                      >
                        <option value="">Select Vendor</option>
                        {this.state.vendors.map(v => (
                          <option key={v.id} value={v.id}>{v.name} (ID: {v.id})</option>
                        ))}
                      </select>
                    ) : (
                      <input
                        placeholder="Vendor_Id"
                        name="vendorid"
                        className="form-control"
                        value={currentUser.profileId}
                        disabled
                      />
                    )}
                  </div>

                  <button
                    type="button"
                    className="btn btn-success"
                    onClick={this.saveOrUpdateEmployee}
                    disabled={this.state.disabled}
                  >
                    {this.state.disabled ? "Saving..." : "Save"}
                  </button>
                  <button
                    type="button"
                    className="btn btn-danger"
                    onClick={this.cancel.bind(this)}
                    style={{ marginLeft: "10px" }}
                    disabled={this.state.disabled}
                  >
                    Cancel
                  </button>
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
  const { user } = state.auth;
  return {
    user,
  };
}

// Wrapper component to use useParams and useSearchParams hook with class component

function CreateEmployeeWrapper(props) {
  const params = useParams();
  const [searchParams] = useSearchParams();
  return <CreateEmployee {...props} params={params} searchParams={searchParams} />;
}

export default connect(mapStateToProps)(CreateEmployeeWrapper);
