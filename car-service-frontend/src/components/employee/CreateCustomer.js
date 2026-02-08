import React, { Component } from "react";
import { connect } from "react-redux";
import { Navigate, useParams } from "react-router-dom";
import EmployeeService from "../../services/EmployeeService";

class CreateCustomer extends Component {
  constructor(props) {
    super(props);
    this.state = {
      // step 2
      id: this.props.params.id,
      name: "",
      email: "",
      password: "",
      address: "",
      contact: "",
      employee_id: "",
      employees: [], // list of employees for dropdown
      disabled: false,
      navigate: null,
    };
    this.changeNameHandler = this.changeNameHandler.bind(this);
    this.changeEmailHandler = this.changeEmailHandler.bind(this);
    this.changePasswordHandler = this.changePasswordHandler.bind(this);
    this.changeAddressHandler = this.changeAddressHandler.bind(this);
    this.changeContactHandler = this.changeContactHandler.bind(this);
    this.changeEmployeeidHandler = this.changeEmployeeidHandler.bind(this);
    this.saveOrUpdateCustomer = this.saveOrUpdateCustomer.bind(this);
  }

  componentDidMount() {
    const { user: currentUser } = this.props;

    // If Vendor, fetch employees
    if (currentUser.role === "VENDOR") {
      EmployeeService.getEmployees(currentUser.profileId).then(res => {
        this.setState({ employees: res.data.data || [] });
      });
    } else if (currentUser.role === "EMPLOYEE") {
      this.setState({ employee_id: currentUser.profileId });
    }

    if (this.state.id === "_add" || !this.state.id || this.state.id === "0") {
      return;
    } else {
      import("../../services/CustomerService").then((module) => {
        const CustomerService = module.default;
        CustomerService.getCustomerById(this.state.id).then((res) => {
          let customer = res.data.data;
          this.setState({
            name: customer.name,
            email: customer.email,
            password: "",
            address: customer.address,
            contact: customer.contact,
            employee_id: customer.employeeId || customer.employee_id, // Handle DTO naming irregularities
          });
        });
      });
    }
  }
  saveOrUpdateCustomer = (e) => {
    const { user: currentUser } = this.props;
    e.preventDefault();

    // Add validation
    if (!this.state.name || !this.state.email || !this.state.address || !this.state.contact) {
      alert("Please fill in all fields (Password optional for update)");
      // Note: validation logic can be improved but sticking to minimal changes
    }

    // Allow password to be empty on update if not changed
    if (this.state.id === "_add" && !this.state.password) {
      alert("Password is required for new customers");
      return;
    }

    this.setState({ disabled: true });

    let customer = {
      name: this.state.name,
      email: this.state.email,
      password: this.state.password,
      address: this.state.address,
      contact: this.state.contact,
      employeeId: this.state.employee_id === "" ? null : this.state.employee_id,
    };

    // Import dynamically or assume imported. Dynamic to ensure correct module load order if issue
    import("../../services/CustomerService").then((module) => {
      const CustomerService = module.default;

      if (this.state.id === "_add") {
        CustomerService.createCustomer(customer)
          .then((res) => {
            const redirectPath = currentUser.role === "VENDOR" ? "/vendor/customer-mgmt" : "/employee/customer-mgmt";
            this.setState({ navigate: redirectPath });
          })
          .catch((error) => {
            console.error("Error creating customer:", error);
            alert("Error creating customer. Please try again.");
            this.setState({ disabled: false });
          });
      } else {
        // Sanitize payload for update
        let updatePayload = {
          name: this.state.name,
          address: this.state.address,
          contact: this.state.contact,
          employeeId: this.state.employee_id ? parseInt(this.state.employee_id) : null
        };

        CustomerService.updateCustomer(updatePayload, this.state.id)
          .then((res) => {
            const redirectPath = currentUser.role === "VENDOR" ? "/vendor/customer-mgmt" : "/employee/customer-mgmt";
            this.setState({ navigate: redirectPath });
          })
          .catch((error) => {
            console.error("Error updating customer:", error);
            alert("Error updating customer: " + (error.response?.data?.message || error.message));
            this.setState({ disabled: false });
          });
      }
    });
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
  changeAddressHandler = (event) => {
    this.setState({ address: event.target.value });
  };
  changeContactHandler = (event) => {
    this.setState({ contact: event.target.value });
  };
  changeEmployeeidHandler = (event) => {
    this.setState({ employee_id: event.target.value });
  };

  cancel() {
    const { user: currentUser } = this.props;
    const redirectPath = currentUser.role === "VENDOR" ? "/vendor/customer-mgmt" : "/employee/customer-mgmt";
    this.setState({ navigate: redirectPath });
  }

  getTitle() {
    if (this.state.id === "_add") {
      return <h3 className="text-center">Add Customer</h3>;
    } else {
      return <h3 className="text-center">Update Customer</h3>;
    }
  }
  render() {
    if (this.state.navigate) {
      return <Navigate to={this.state.navigate} replace />;
    }

    const { user: currentUser } = this.props;
    return (
      <div>
        <br></br>
        <div className="container">
          <div className="row">
            <div className="card col-md-6 offset-md-3 offset-md-3">
              {this.getTitle()} {/* {currentUser.profileId} */}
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
                    <label> Address: </label>
                    <input
                      placeholder="Address"
                      name="address"
                      className="form-control"
                      value={this.state.address}
                      onChange={this.changeAddressHandler}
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
                    <label> Employee </label>
                    {currentUser.role === "VENDOR" ? (
                      <select
                        className="form-control"
                        value={this.state.employee_id}
                        onChange={this.changeEmployeeidHandler}
                      >
                        <option value="">Select Employee</option>
                        {this.state.employees.map(emp => (
                          <option key={emp.id} value={emp.id}>{emp.name}</option>
                        ))}
                      </select>
                    ) : (
                      <input
                        placeholder="Employee_Id"
                        name="employee_id"
                        className="form-control"
                        value={this.state.employee_id || currentUser.profileId}
                        disabled
                      />
                    )}
                  </div>

                  <button
                    type="button"
                    className="btn btn-success"
                    onClick={this.saveOrUpdateCustomer}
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

// Wrapper component to use useParams hook with class component
function CreateCustomerWrapper(props) {
  const params = useParams();
  return <CreateCustomer {...props} params={params} />;
}

export default connect(mapStateToProps)(CreateCustomerWrapper);
