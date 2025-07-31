package com.skydss.dataaccessplatform.flision.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */

@TableName("flision_dock")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlisionDock implements Serializable {

	private static final long serialVersionUID = 1L;
	/**
	* 机场sn码
	*/
	@TableField("sn")
	@JsonProperty("SN")
	private String SN;

	/**
	* 名称
	*/
	@TableField("call_sign")
	private String callSign;

	/**
	* 网关设备
	*/
	@TableField("gateway")
	private String gateway;

	/**
	* 网关设备名称
	*/
	@TableField("name")
	private String name;

	/**
	* 最后一次绑定时间
	*/
	@TableField("last_bind_at")
	//10位时间戳
	private Timestamp lastBindAt;

	/**
	* 是否在线
	*/
	@TableField("online")
	private String online;

	@TableField("serial")
	private String serial;

	@TableField("type")
	private String type;

	@TableField("model_key")
	private String modelKey;

	@TableField("firmware_version")
	private String firmwareVersion;

	@TableField("wpmz_version")
	private String wpmzVersion;

	@TableField("bind_org")
	private String bindOrg;

	/**
	* 是否弃用
	*/
	@TableField("deprecated")
	private String deprecated;

	@TableField("longitude")
	private String longitude;

	@TableField("latitude")
	private String latitude;

	@TableField("altitude")
	private String altitude;

	@TableField("project_id")
	private String projectId;

	@TableField("create_at")

	private Timestamp createAt;

	@TableField("update_at")

	private Timestamp updateAt;

	public String getSN() {
		return SN;
	}

	public void setSN(String SN) {
		this.SN = SN;
	}

	public String getCallSign() {
		return callSign;
	}

	public void setCallSign(String callSign) {
		this.callSign = callSign;
	}

	public String getGateway() {
		return gateway;
	}

	public void setGateway(String gateway) {
		this.gateway = gateway;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Timestamp getLastBindAt() {
		return lastBindAt;
	}

	public void setLastBindAt(Timestamp lastBindAt) {
		//变成13位
		lastBindAt = new Timestamp(lastBindAt.getTime() * 1000);
		this.lastBindAt = lastBindAt;
	}

	public String getOnline() {
		return online;
	}

	public void setOnline(String online) {
		this.online = online;
	}

	public String getSerial() {
		return serial;
	}

	public void setSerial(String serial) {
		this.serial = serial;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getModelKey() {
		return modelKey;
	}

	public void setModelKey(String modelKey) {
		this.modelKey = modelKey;
	}

	public String getFirmwareVersion() {
		return firmwareVersion;
	}

	public void setFirmwareVersion(String firmwareVersion) {
		this.firmwareVersion = firmwareVersion;
	}

	public String getWpmzVersion() {
		return wpmzVersion;
	}

	public void setWpmzVersion(String wpmzVersion) {
		this.wpmzVersion = wpmzVersion;
	}

	public String getBindOrg() {
		return bindOrg;
	}

	public void setBindOrg(String bindOrg) {
		this.bindOrg = bindOrg;
	}

	public String getDeprecated() {
		return deprecated;
	}

	public void setDeprecated(String deprecated) {
		this.deprecated = deprecated;
	}

	public String getLongitude() {
		return longitude;
	}

	public void setLongitude(String longitude) {
		this.longitude = longitude;
	}

	public String getLatitude() {
		return latitude;
	}

	public void setLatitude(String latitude) {
		this.latitude = latitude;
	}

	public String getAltitude() {
		return altitude;
	}

	public void setAltitude(String altitude) {
		this.altitude = altitude;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public Timestamp getCreateAt() {
		return createAt;
	}

	public void setCreateAt(Timestamp createAt) {
		this.createAt = createAt;
	}

	public Timestamp getUpdateAt() {
		return updateAt;
	}

	public void setUpdateAt(Timestamp updateAt) {
		this.updateAt = updateAt;
	}
}