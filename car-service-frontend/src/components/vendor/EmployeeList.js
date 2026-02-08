import React, { Component } from "react";
import { connect } from "react-redux";
import { useNavigate, useParams } from 'react-router-dom';
import EmployeeService from "../../services/EmployeeService";

function withRouter(Component) {
  function ComponentWithRouterProp(props) {
    let navigate = useNavigate();
    let params = useParams(); // Add useParams
    return (
      <Component
        {...props}
        router={{ navigate, params }}
      />
    );
  }
  return ComponentWithRouterProp;
}

class EmployeeList extends Component {
  constructor(props) {
    super(props);

    this.state = {
      employees: [],
      isError: false,
    };
    this.addEmployee = this.addEmployee.bind(this);
    this.editEmployee = this.editEmployee.bind(this);
    this.deleteEmployee = this.deleteEmployee.bind(this);
    this.viewCustomers = this.viewCustomers.bind(this);
  }

  deleteEmployee(id) {
    EmployeeService.deleteEmployee(id)
      .then((res) => {
        this.setState({
          employees: this.state.employees.filter((employee) => employee.id !== id),
        });
      })
      .catch((error) => {
        this.setState({ isError: true });
        console.log("Error while deleting employee");
        alert("Error while deleting employee")
      });
  }
  editEmployee(id) {
    this.props.router.navigate(`/add-employee/${id}`);
  }

  componentDidMount() {
    const { user: currentUser } = this.props;
    const { params } = this.props.router;

    let vendorId = null;
    if (params && params.vendorId) {
      vendorId = params.vendorId; // Admin view
    } else if (currentUser && currentUser.profileId) {
      vendorId = currentUser.profileId; // Vendor view
    }

    if (vendorId) {
      EmployeeService.getEmployees(vendorId).then((res) => {
        this.setState({ employees: res.data.data });
      }).catch(err => {
        console.error("Error fetching employees", err);
      });
    } else if (currentUser.role === 'ADMIN') {
      EmployeeService.getAllEmployees().then((res) => {
        this.setState({ employees: res.data.data });
      }).catch(err => {
        console.error("Error fetching all employees", err);
      });
    }
  }

  viewCustomers(id) {
    this.props.router.navigate(`/admin/employee-customers/${id}`);
  }

  addEmployee() {
    const { params } = this.props.router;
    let url = "/add-employee/_add";
    if (params && params.vendorId) {
      url += `?vendorId=${params.vendorId}`;
    }
    this.props.router.navigate(url);
  }

  render() {
    return (
      <div>
        <h2 className="text-center">Employee List</h2>
        <div className="row">
          <button className="btn btn-primary" onClick={this.addEmployee}>
            Add Employee
          </button>
        </div>
        <br></br>
        <div className="row">
          <table className="table table-striped table-bordered">
            <thead>
              <tr>
                <th> No</th>
                <th> Name</th>
                <th> Email</th>
                <th> Contact</th>
                <th> Address</th>
                <th> Password</th>
                <th> BirthDate</th>
                <th> Vendor</th>
                <th> Actions</th>
              </tr>
            </thead>
            <tbody>
              {this.state.employees.map((employee) => (
                <tr key={employee.id}>
                  <td> {employee.id} </td>
                  <td> {employee.name} </td>
                  <td> {employee.email}</td>
                  <td> {employee.contact}</td>
                  <td> {employee.address}</td>
                  <td> {employee.password}</td>
                  <td> {employee.birthDate} </td>
                  <td> {employee.vendorName} (ID: {employee.vendorId})</td>
                  <td>
                    <button
                      onClick={() => this.editEmployee(employee.id)}
                      className="btn btn-info"
                    >
                      Update
                    </button>
                    <button
                      style={{ marginLeft: "10px" }}
                      onClick={() => this.deleteEmployee(employee.id)}
                      className="btn btn-danger"
                    >
                      Delete
                    </button>
                    {this.props.user.role === 'ADMIN' && (
                      <button
                        style={{ marginLeft: "10px" }}
                        onClick={() => this.viewCustomers(employee.id)}
                        className="btn btn-warning"
                      >
                        Customers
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

export default connect(mapStateToProps)(withRouter(EmployeeList));
