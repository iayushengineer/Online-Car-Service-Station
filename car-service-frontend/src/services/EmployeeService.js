import axios from 'axios';
import authHeader from "./auth-header";
import { API_URL } from "../config";

const EMPLOYEE_API_BASE_URL = API_URL;

class EmployeeService {

  getEmployees(vendorId) {
    return axios.get(EMPLOYEE_API_BASE_URL + "/employees/vendor/" + vendorId, {
      headers: authHeader(),
    });
  }

  getAllEmployees() {
    return axios.get(EMPLOYEE_API_BASE_URL + "/employees/search", {
      headers: authHeader(),
    });
  }

  createEmployee(employee) {
    return axios.post(EMPLOYEE_API_BASE_URL + "/employees/create", employee, {
      headers: authHeader(),
    });
  }

  getEmployeeById(employeeId) {
    return axios.get(EMPLOYEE_API_BASE_URL + '/employees/' + employeeId, {
      headers: authHeader(),
    });
  }

  updateEmployee(employee, employeeId) {
    return axios.put(EMPLOYEE_API_BASE_URL + '/employees/' + employeeId, employee, {
      headers: authHeader(),
    });
  }

  deleteEmployee(employeeId) {
    return axios.delete(EMPLOYEE_API_BASE_URL + '/employees/' + employeeId, {
      headers: authHeader(),
    });
  }






  getCustomers() {
    return axios.get(EMPLOYEE_API_BASE_URL + "/employee/customerlist", {
      headers: authHeader(),
    });
  }

  createCustomer(customer) {
    return axios.post(EMPLOYEE_API_BASE_URL + "/employee/customer/signup", customer, {
      headers: authHeader(),
    });
  }

  getCustomerById(customerId) {
    if (!customerId || customerId === 0 || customerId === "0") {
      return Promise.reject(new Error("Invalid customer ID"));
    }
    return axios.get(EMPLOYEE_API_BASE_URL + '/employee/customer/' + customerId, {
      headers: authHeader(),
    });
  }

  updateCustomer(customer, customerId) {
    return axios.put(EMPLOYEE_API_BASE_URL + '/employee/editCustomer/' + customerId, customer, {
      headers: authHeader(),
    });
  }

  deleteCustomer(customerId) {
    return axios.delete(EMPLOYEE_API_BASE_URL + '/employee/deleteCustomer/' + customerId, {
      headers: authHeader(),
    });
  }

  getServices(customerId) {
    return axios.get(
      EMPLOYEE_API_BASE_URL + "/employee/services/" + customerId,
      {
        headers: authHeader(),
      }
    );
  }

  getServiceById(requestId) {
    return axios.get(
      EMPLOYEE_API_BASE_URL + "/employee/servicereq/" + requestId,
      {
        headers: authHeader(),
      }
    );
  }

  createService(service, customerId) {
    return axios.post(
      EMPLOYEE_API_BASE_URL + "/employee/addService/" + customerId,
      service,
      {
        headers: authHeader(),
      }
    );
  }
  updateService(service, requestId) {
    return axios.post(EMPLOYEE_API_BASE_URL + "/employee/updateService/" + requestId, service, {
      headers: authHeader(),
    });
  }


  createInvoice(service, requestId) {
    return axios.put(
      EMPLOYEE_API_BASE_URL + "/employee/service/createInvoice/" + requestId,
      service,
      {
        headers: authHeader(),
      }
    );
  }
}

const employeeService = new EmployeeService();
export default employeeService;