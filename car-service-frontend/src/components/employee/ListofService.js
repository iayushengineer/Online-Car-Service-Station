import React, { Component } from "react";
import { connect } from "react-redux";
import { useNavigate } from "react-router-dom";
import EmployeeService from "../../services/EmployeeService";

class ListofService extends Component {
  constructor(props) {
    super(props);

    this.state = {
      services: [],
      isError: false,
    };
    this.addService = this.addService.bind(this);
    this.editService = this.editService.bind(this);
    this.handleStatusChange = this.handleStatusChange.bind(this);
  }

  createServiceInvoice(customerId, requestId) {
    this.props.navigate(`/generate-invoice/${customerId}/${requestId}`);
  }
  editService(id, pid) {
    this.props.navigate(`/add-service/${id}/${pid}`);
  }

  handleStatusChange(e, requestId) {
    const newStatus = e.target.value;
    const serviceUpdate = {
      status: newStatus
    };

    EmployeeService.updateService(serviceUpdate, requestId)
      .then((res) => {
        // Update local state to reflect change immediately
        this.setState(prevState => ({
          services: prevState.services.map(service =>
            service.requestId === requestId ? { ...service, status: newStatus } : service
          )
        }));
      })
      .catch(err => {
        console.error("Error updating status:", err);
        alert("Failed to update status");
      });
  }

  componentDidMount() {
    const { user: currentUser } = this.props;

    if (currentUser.role === 'VENDOR') {
      import("../../services/VendorService").then((module) => {
        const VendorService = module.default;
        VendorService.getServices(currentUser.profileId).then((res) => {
          this.setState({ services: res.data.data });
        }).catch(err => {
          console.error("Error fetching vendor services", err);
          this.setState({ isError: true });
        });
      });
    } else if (currentUser.role === 'ADMIN') {
      import("../../services/AdminService").then((module) => {
        const AdminService = module.default;
        AdminService.getAllServices().then((res) => {
          this.setState({ services: res.data.data });
        }).catch(err => {
          console.error("Error fetching admin services", err);
          this.setState({ isError: true });
        });
      });
    } else {
      EmployeeService.getServices(currentUser.profileId).then((res) => {
        this.setState({ services: res.data.data });
      }).catch(err => {
        console.error("Error fetching employee services", err);
        this.setState({ isError: true });
      });
    }
  }

  addService() {
    this.props.navigate(`/add-service/_add/${1}`);
  }

  viewServiceInvoice(customerId, requestId) {
    this.props.navigate(`/employee/view-invoice/${customerId}/${requestId}`);
  }

  render() {
    return (
      <div>
        <h2 className="text-center">Service List</h2>
        <div className="row">
          <button className="btn btn-primary" onClick={this.addService}>
            Add Service
          </button>
        </div>
        <br></br>
        <div className="row">
          <table className="table table-striped table-bordered">
            <thead>
              <tr>
                <th> No </th>
                <th> Vehicle Reg No.</th>
                <th> Vehicle Type</th>
                <th> Vehicle Brand</th>
                <th> Vehicle Model</th>
                <th> Delivery Type</th>
                <th> Customer Id</th>
                <th> Status</th>
                <th> Actions</th>
              </tr>
            </thead>
            <tbody>
              {this.state.services.map((service, index) => (
                <tr key={service.requestId}>
                  <td> {index + 1} </td>
                  <td> {service.vehicleRegNo} </td>
                  <td> {service.vehicleType} </td>
                  <td> {service.vehicleBrand}</td>
                  <td> {service.vehicleModel}</td>
                  <td> {service.deliveryType} </td>
                  <td> {service.customerId} </td>
                  {/* <td> {service.status} </td> */}
                  <td>
                    {service.status === "INVOICEGENERATED" || service.status === "PAID" ? (
                      service.status
                    ) : (
                      <select
                        className="form-control"
                        value={service.status}
                        onChange={(e) => this.handleStatusChange(e, service.requestId)}
                      >
                        <option value="CREATED">CREATED</option>
                        <option value="INPROGRESS">IN PROCESS</option>
                        <option value="COMPLETED">COMPLETED</option>
                      </select>
                    )}
                  </td>
                  <td>
                    {service.status === "COMPLETED" && service.customerId && service.customerId !== 0 && (
                      <button
                        style={{ marginLeft: "10px" }}
                        onClick={() =>
                          this.createServiceInvoice(
                            service.customerId,
                            service.requestId
                          )
                        }
                        className="btn btn-info"
                      >
                        Create Invoice
                      </button>
                    )}
                    {(service.status === "CREATED" ||
                      service.status === "INPROGRESS") && (
                        <button
                          style={{ marginLeft: "10px" }}
                          onClick={() => this.editService(service.requestId, service.packageId)}
                          className="btn btn-info"
                        >
                          Edit
                        </button>
                      )}

                    {service.status === "INVOICEGENERATED" && service.customerId && service.customerId !== 0 && (
                      <button
                        style={{ marginLeft: "10px" }}
                        onClick={() =>
                          this.viewServiceInvoice(
                            service.customerId,
                            service.requestId
                          )
                        }
                        className="btn btn-info"
                      >
                        View Invoice
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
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

function WithRouter(props) {
  const navigate = useNavigate();
  return <ListofService {...props} navigate={navigate} />;
}

export default connect(mapStateToProps)(WithRouter);
