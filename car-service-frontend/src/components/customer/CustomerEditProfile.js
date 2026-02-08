import React, { Component } from "react";
import { connect } from "react-redux";
import { Navigate, useParams } from "react-router-dom";
import CustomerService from "../../services/CustomerService";

class CustomerEditProfile extends Component {
  constructor(props) {
    super(props);

    this.state = {
      id: this.props.params.id,
      name: "",
      email: "",
      birthDate: "",
      password: "", // Re-added
      address: "",
      contact: "",
      disabled: false,
      navigate: null
    };
    this.changeNameHandler = this.changeNameHandler.bind(this);
    this.changeBirthDateHandler = this.changeBirthDateHandler.bind(this);
    this.changePasswordHandler = this.changePasswordHandler.bind(this); // Re-added
    this.changeAddressHandler = this.changeAddressHandler.bind(this);
    this.changeContactHandler = this.changeContactHandler.bind(this);
    this.saveOrUpdateCustomer = this.saveOrUpdateCustomer.bind(this);
  }

  componentDidMount() {
    if (this.state.id === "_add") {
      return;
    } else {
      const { user: currentUser } = this.props;
      CustomerService.getCustomerByEmail(currentUser.email).then((res) => {
        let customer = res.data.data;
        this.setState({
          name: customer.name,
          email: customer.email,
          birthDate: customer.birthDate || "",
          address: customer.address,
          contact: customer.contact,
        });
      });
    }
  }

  saveOrUpdateCustomer = (e) => {
    const { user: currentUser } = this.props;
    e.preventDefault();

    // Add validation
    if (!this.state.name || !this.state.address) {
      alert("Please fill in all required fields (Name, Address)");
      return;
    }

    this.setState({ disabled: true });

    let customer = {
      name: this.state.name,
      email: this.state.email,
      birthDate: this.state.birthDate || null,
      address: this.state.address,
      contact: this.state.contact,
    };

    // 1. Update Profile (always)
    CustomerService.updateCustomerProfile(customer, currentUser.email)
      .then(() => {
        // 2. Update Password (if provided)
        if (this.state.password) {
          CustomerService.updatePassword(currentUser.email, this.state.password)
            .then(() => {
              alert("Profile and Password updated successfully!");
              this.setState({ navigate: "/profile" });
            })
            .catch((err) => {
              console.error("Password update error:", err);
              alert("Profile updated, BUT Password update failed! Check console.");
              this.setState({ disabled: false });
            });
        } else {
          alert("Profile updated successfully!");
          this.setState({ navigate: "/profile" });
        }
      })
      .catch((error) => {
        console.error("Error updating profile:", error);
        alert("Error updating profile. Please try again.");
        this.setState({ disabled: false });
      });
  };

  changeNameHandler = (event) => {
    this.setState({ name: event.target.value });
  };

  changeBirthDateHandler = (event) => {
    this.setState({ birthDate: event.target.value });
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

  cancel() {
    this.setState({ navigate: "/home" });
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
                      disabled
                    />
                  </div>

                  <div className="form-group">
                    <label> Birth Date: </label>
                    <input
                      placeholder="YYYY-MM-DD"
                      type="date"
                      name="birthDate"
                      className="form-control"
                      value={this.state.birthDate}
                      onChange={this.changeBirthDateHandler}
                    />
                  </div>

                  {/* Password Field Re-added */}
                  <div className="form-group">
                    <label> New Password (leave blank to keep current): </label>
                    <input
                      placeholder="New Password"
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

                  <button
                    type="button"
                    className="btn btn-success"
                    onClick={this.saveOrUpdateCustomer}
                    disabled={this.state.disabled}
                    style={{ marginTop: "10px" }}
                  >
                    {this.state.disabled ? "Updating..." : "Update"}
                  </button>
                  <button
                    type="button"
                    className="btn btn-danger"
                    onClick={this.cancel.bind(this)}
                    style={{ marginLeft: "10px", marginTop: "10px" }}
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
function CustomerEditProfileWrapper(props) {
  const params = useParams();
  return <CustomerEditProfile {...props} params={params} />;
}

export default connect(mapStateToProps)(CustomerEditProfileWrapper);

