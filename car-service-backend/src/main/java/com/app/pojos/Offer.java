package com.app.pojos;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "offer")
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "offer_id")
    private Integer offerId;

    @Column(name = "offer_name", length = 100)
    private String offerName;

    @Column(name = "offer_description", length = 500)
    private String offerDescription;

    @Column(name = "offer_discount")
    private Double offerDiscount;

    @Column(name = "min_value")
    private Double minValue;

    @Column(name = "valid_from")
    private LocalDate validFrom;

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Column
    private Boolean active = true;

    public Offer() {
    }

    public Offer(Integer offerId, String offerName, String offerDescription, Double offerDiscount,
                Double minValue, LocalDate validFrom, LocalDate validTo, Boolean active) {
        this.offerId = offerId;
        this.offerName = offerName;
        this.offerDescription = offerDescription;
        this.offerDiscount = offerDiscount;
        this.minValue = minValue;
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.active = active;
    }

    public Integer getOfferId() {
        return offerId;
    }

    public void setOfferId(Integer offerId) {
        this.offerId = offerId;
    }

    public String getOfferName() {
        return offerName;
    }

    public void setOfferName(String offerName) {
        this.offerName = offerName;
    }

    public String getOfferDescription() {
        return offerDescription;
    }

    public void setOfferDescription(String offerDescription) {
        this.offerDescription = offerDescription;
    }

    public Double getOfferDiscount() {
        return offerDiscount;
    }

    public void setOfferDiscount(Double offerDiscount) {
        this.offerDiscount = offerDiscount;
    }

    public Double getMinValue() {
        return minValue;
    }

    public void setMinValue(Double minValue) {
        this.minValue = minValue;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
