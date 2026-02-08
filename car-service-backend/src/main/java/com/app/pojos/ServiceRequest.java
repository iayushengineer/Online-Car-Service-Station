package com.app.pojos;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "service_request")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "package_id")
    private ServicePackage servicePackage;

    @Column(name = "vehicle_type", length = 45)
    private String vehicleType;

    @Column(name = "vehicle_model", length = 45)
    private String vehicleModel;

    @Column(name = "vehicle_brand", length = 45)
    private String vehicleBrand;

    @Column(name = "vehicle_reg_no", length = 45)
    private String vehicleRegNo;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "service_date")
    private LocalDate serviceDate = LocalDate.now();

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Column(name = "out_date")
    private LocalDate outDate;

    @Column(name = "delivery_type")
    private String deliveryType;

    @Column(name = "status")
    private String status = "PENDING";

    @Column(name = "labour_charges")
    private Double labourCharges = 0.0;

    @Column(name = "discount")
    private Double discount = 0.0;

    @Column(name = "product_charges")
    private Double productCharges = 0.0;

    @Column(name = "total")
    private Double total = 0.0;

    public ServiceRequest() {
    }

    public ServiceRequest(Integer requestId, Customer customer, ServicePackage servicePackage,
                          String vehicleType, String vehicleModel, String vehicleBrand, String vehicleRegNo,
                          LocalDate serviceDate, LocalDate outDate, String deliveryType, String status,
                          Double labourCharges, Double discount, Double productCharges, Double total) {
        this.requestId = requestId;
        this.customer = customer;
        this.servicePackage = servicePackage;
        this.vehicleType = vehicleType;
        this.vehicleModel = vehicleModel;
        this.vehicleBrand = vehicleBrand;
        this.vehicleRegNo = vehicleRegNo;
        this.serviceDate = serviceDate;
        this.outDate = outDate;
        this.deliveryType = deliveryType;
        this.status = status;
        this.labourCharges = labourCharges;
        this.discount = discount;
        this.productCharges = productCharges;
        this.total = total;
    }

    public Integer getRequestId() {
        return requestId;
    }

    public void setRequestId(Integer requestId) {
        this.requestId = requestId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public ServicePackage getServicePackage() {
        return servicePackage;
    }

    public void setServicePackage(ServicePackage servicePackage) {
        this.servicePackage = servicePackage;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }

    public void setVehicleModel(String vehicleModel) {
        this.vehicleModel = vehicleModel;
    }

    public String getVehicleBrand() {
        return vehicleBrand;
    }

    public void setVehicleBrand(String vehicleBrand) {
        this.vehicleBrand = vehicleBrand;
    }

    public String getVehicleRegNo() {
        return vehicleRegNo;
    }

    public void setVehicleRegNo(String vehicleRegNo) {
        this.vehicleRegNo = vehicleRegNo;
    }

    public LocalDate getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDate serviceDate) {
        this.serviceDate = serviceDate;
    }

    public LocalDate getOutDate() {
        return outDate;
    }

    public void setOutDate(LocalDate outDate) {
        this.outDate = outDate;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getLabourCharges() {
        return labourCharges;
    }

    public void setLabourCharges(Double labourCharges) {
        this.labourCharges = labourCharges;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getProductCharges() {
        return productCharges;
    }

    public void setProductCharges(Double productCharges) {
        this.productCharges = productCharges;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}
