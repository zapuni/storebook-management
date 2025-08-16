package com.storebook.model;

public class Address {
    private String id;
    private String accountId;
    private String houseNo;
    private String street;
    private String commune;
    private String district;
    private String province;
    private boolean isDefault;

    private String customId;

    public Address() {}

    public Address(String accountId, String houseNo, String street, String commune, String district, String province, boolean isDefault) {
        this.accountId = accountId;
        this.houseNo = houseNo;
        this.street = street;
        this.commune = commune;
        this.district = district;
        this.province = province;
        this.isDefault = isDefault;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
        this.customId = String.format("ADDR%06d", Integer.parseInt(id));
    }

    public String getCustomId() {
        return customId;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getHouseNo() {
        return houseNo;
    }

    public void setHouseNo(String houseNo) {
        this.houseNo = houseNo;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCommune() {
        return commune;
    }

    public void setCommune(String commune) {
        this.commune = commune;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public void setDefault(boolean aDefault) {
        isDefault = aDefault;
    }

    public String getFullAddress() {
        return String.format("%s, %s, %s, %s, %s", houseNo, street, commune, district, province);
    }
}
