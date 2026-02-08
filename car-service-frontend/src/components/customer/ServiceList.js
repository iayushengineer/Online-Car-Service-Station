import React, { Component } from "react";
import { connect } from "react-redux";
import { Navigate } from "react-router-dom";
import CustomerService from "../../services/CustomerService";

class ServiceList extends Component {
  constructor(props) {
    super(props);

    this.state = {
      services: [],
      isError: false,
      navigate: null,
    };
    this.addService = this.addService.bind(this);
    this.editService = this.editService.bind(this);
    this.deleteServicer = this.deleteService.bind(this);
  }

  deleteService(id) {
    CustomerService.deleteService(id)
      .then((res) => {
        this.setState({
          services: this.state.services.filter((service) => service.id !== id),
        });
      })
      .catch((error) => {
        this.setState({ isError: true });
        console.log("Error while deleting vendor");
        alert("Error while deleting vendor");
      });
  }
  viewInvoice(requestId, customerId) {
    this.setState({
      navigate: `/customer/print-invoice/${customerId}/${requestId}`
    });
  }
  editService(id) {
    this.setState({
      navigate: `/add-service/${id}`
    });
  }

  componentDidMount() {
    const { user: currentUser } = this.props;
    CustomerService.getServices(currentUser.profileId).then((res) => {
      this.setState({ services: res.data.data });
    });
  }

  addService() {
    this.setState({
      navigate: `/customer/add-service/_add/${1}`
    });
  }

  render() {
    if (this.state.navigate) {
      return <Navigate to={this.state.navigate} replace />;
    }

    return (
      <div>
        <h2 className="text-center">Service List</h2>
        <div className="row">
          <button className="btn btn-primary" onClick={this.addService}>
            Book Service
          </button>
        </div>
        <br></br>
        <div className="row">
          <table className="table table-striped table-bordered">
            <thead>
              <tr>
                <th> No</th>
                <th> Vehicle Reg No.</th>
                <th> Vehicle Type</th>
                <th> Vehicle Brand</th>
                <th> Vehicle Model</th>
                <th> Delivery Type</th>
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
                  <td>
                    <span className={`badge ${service.status === "PENDING" ? "bg-warning" :
                        service.status === "IN_PROGRESS" ? "bg-info" :
                          service.status === "COMPLETED" ? "bg-success" :
                            service.status === "INVOICEGENERATED" ? "bg-primary" :
                              "bg-secondary"
                      }`}>
                      {service.status || "PENDING"}
                    </span>
                  </td>
                  <td>
                    {service.status === "INVOICEGENERATED" && (
                      <button
                        className="btn btn-sm btn-info"
                        onClick={() =>
                          this.viewInvoice(
                            service.requestId,
                            service.customerId
                          )
                        }
                      >
                        View Invoice
                      </button>
                    )}
                    {(!service.status || service.status === "PENDING") && (
                      <span className="text-muted">Awaiting Processing</span>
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

export default connect(mapStateToProps)(ServiceList);
