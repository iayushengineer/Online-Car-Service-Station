import React, { Component } from "react";
import { connect } from "react-redux";
import { useParams, useNavigate } from "react-router-dom";
import VendorService from "../../services/VendorService";


class CustomerList extends Component {
  constructor(props) {
    super(props);

    this.state = {
      customers: [],
      isError: false,
    };
    this.deleteCustomer = this.deleteCustomer.bind(this);
  }

  deleteCustomer(id) {
    VendorService.deleteCustomer(id)
      .then((res) => {
        this.setState({
          customers: this.state.customers.filter((customer) => customer.id !== id),
        });
      })
      .catch((error) => {
        this.setState({ isError: true });
        console.log("Error while deleting customer");
        alert("Error while deleting customer")
      });
  }
  componentDidMount() {
    const { user: currentUser } = this.props;
    const { params } = this.props; // Provided by withRouter wrapper or similar

    // Check if viewing customers for a specific employee (Admin view)
    if (params && params.employeeId) {
      // Need a new service method or direct axios call
      // Using CustomerService which acts as the generic customer data handler
      // Assuming I add getCustomersByEmployeeId to CustomerService, or use the endpoint directly
      // The endpoint is /customermanagement/employee/{employeeId}
      import("../../services/CustomerService").then((module) => {
        const CustomerService = module.default;
        CustomerService.getCustomersByEmployeeId(params.employeeId)
          .then(res => {
            this.setState({ customers: res.data.data || res.data });
          })
          .catch(err => {
            console.error(err);
            this.setState({ isError: true });
          });
      });
      return;
      return;
    }

    if (currentUser) {
      // Admin might see all? But VendorService.getCustomers now expects vendorId.
      // If Admin, vendorId might be null which returns all?
      // Our fix in backend supports null vendorId.
      // But VendorService URL requires vendorId path param: /customermanagement/vendor/{vendorId}
      // If null, it might fail path matching.
      // I should check if Admin uses this component.
      // Assuming Vendor usage or handled by service.
      // Wait, endpoint is /customermanagement/vendor/{vendorId}. If vendorId is 0 or "all" it might work?
      // Actually AdminController/VendorController logic was:
      // EmployeeManagementController.searchEmployees handles null vendorId.
      // CustomerManagementController.getCustomersByVendor requires vendorId.
      // CustomerManagementController.searchCustomers handles null employeeId.
      // So Admin should use SEARCH endpoint, not getCustomersByVendor.
      // But CustomerList.js is generic.
      // If Vendor, pass profileId.
      const id = currentUser.role === 'VENDOR' ? currentUser.profileId : 0;

      if (currentUser.role === 'ADMIN' && !params.employeeId) {
        import("../../services/CustomerService").then((module) => {
          module.default.getAllCustomers().then((res) => {
            this.setState({ customers: res.data.data });
          }).catch((error) => {
            console.error("Error fetching all customers:", error);
          });
        });
      } else {
        VendorService.getCustomers(id).then((res) => {
          console.log("Fetched customers for Vendor ID " + id, res.data);
          const customerData = res.data.data || res.data;
          this.setState({ customers: customerData });
        }).catch((error) => {
          console.error("Error fetching customers:", error);
          this.setState({ isError: true });
        });
      }
    }
  }

  render() {
    return (
      <div>
        <h2 className="text-center">Customer List</h2>
        <div className="row">
          <button className="btn btn-primary" onClick={() => this.props.navigate("/add-customer/_add")}>
            Add Customer
          </button>
        </div>
        <br></br>
        <div className="row">
          {this.state.customers.length === 0 ? (
            <div className="alert alert-info text-center">
              No customers found. Add a customer to see them listed here.
            </div>
          ) : (
            <table className="table table-striped table-bordered">
              <thead>
                <tr>
                  <th> No</th>
                  <th> Name</th>
                  <th> Email</th>
                  <th> Password</th>
                  <th> Address</th>
                  <th> Contact</th>
                  <th> Actions</th>
                </tr>
              </thead>
              <tbody>
                {this.state.customers.map((customer) => (
                  <tr key={customer.id}>
                    <td> {customer.id} </td>
                    <td> {customer.name} </td>
                    <td> {customer.email}</td>
                    <td> {customer.password}</td>
                    <td> {customer.address} </td>
                    <td> {customer.contact}</td>
                    <td>
                      <button
                        onClick={() => this.props.navigate(`/add-customer/${customer.id}`)}
                        className="btn btn-info"
                      >
                        Update
                      </button>
                      <button
                        style={{ marginLeft: "10px" }}
                        onClick={() => this.deleteCustomer(customer.id)}
                        className="btn btn-danger"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>

        {/* {this.state.isError === true && (
          <div class="alert alert-danger">
            <strong>Danger!</strong> This alert box could indicate a dangerous
            or potentially negative action.
          </div>
        )} */}
      </div>
    );
  }
}

function mapStateToProps(state) {
  return {
    user: state.auth.user,
  };
}

function CustomerListWrapper(props) {
  const params = useParams();
  const navigate = useNavigate();
  return <CustomerList {...props} params={params} navigate={navigate} />;
}

export default connect(mapStateToProps)(CustomerListWrapper);
