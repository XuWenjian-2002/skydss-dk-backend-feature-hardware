package com.skydss.dataaccessplatform.flision.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * 1
 *
 * @author yjh 
 * @since 2024-11-20
 */
@TableName("flision_flight_task")
@JsonIgnoreProperties(ignoreUnknown = true)
public class FlisionFlightTask implements Serializable {

	private static final long serialVersionUID = 1L;

/** "id": "4f0c0092-ef20-4a34-b652-c3fec93e6374",
				"create_at": "1732265612810",
				"update_at": "1732265946298",
				"execute_at": "1732265613",
				"complete_at": "-1",
				"tp_task": 0,
				"tp_wayline": 2,
				"progress": 95,
				"rth": 100,
				"rth_mode": 1,
				"rc_lost_action": 0,
				"err_code": 322282,
				"ready_cond": null,
				"exec_cond": null,
				"ooc": 0,
				"c_step": "Log list retrieval - Upload log list results",
				"c_wp": 0,
				"media": 0,
				"uploadedFiles": "0",
				"gateway": "7CTDM1B00B6564",
				"status": "failed",
				"url": "http://120.78.156.216:6951/api/file/download/d124a4b8-80da-479c-b01f-02e7d4da3e6b",
				"checksum": "4acd9dc2d3c1ccf851a8f5fa2a20cca0",
				"fail_reason": "(322282) Task stopped. Aircraft control obtained by cloud user or Controller B.",
				"bps": "{\"index\":0,\"state\":1,\"progress\":0.0,\"wayline_id\":0,\"break_reason\":1282,\"latitude\":23.04477,\"longitude\":113.78012,\"height\":321.4784,\"attitude_head\":-3}",
				"preExecuteTime": "1732265622140",
				"projectId": "5303cf4a-1288-4d45-831c-4b1ea8792f48",
				"workspace": "flision",
				"waylineId": "6fdfc09c-81d2-4970-9891-1217aa07d2d1",
				"waylineName": "面状航线测试.kmz",
				"waylineType": "mapping3d",
				"fileId": "d124a4b8-80da-479c-b01f-02e7d4da3e6b",
				"uploadProgress": 0 */

 	private String id;
	 private Timestamp create_at;
	 private Timestamp update_at;
	 private Timestamp execute_at;
	 private Timestamp complete_at;
	 private Integer tp_task;
	 private Integer tp_wayline;
	 private Integer progress;
	 private Integer rth;
	 private Integer rth_mode;
	 private Integer rc_lost_action;
	 private Integer err_code;
	 private String ready_cond;
	 private String exec_cond;
	 private Integer ooc;
	 private String c_step;
	 private Integer c_wp;
	 private Integer media;
	 private String uploadedFiles;
	 private String gateway;
	 private String status;
	 private String url;
	 private String checksum;
	 private String fail_reason;
	 private String bps;
	 private Timestamp preExecuteTime;
	 private String projectId;
	 private String workspace;
	 private String waylineId;
	 private String waylineName;
	 private String waylineType;
	 private String fileId;
	 private Integer uploadProgress;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public Timestamp getCreate_at() {
		return create_at;
	}

	public void setCreate_at(Timestamp create_at) {
		this.create_at = create_at;
	}

	public Timestamp getUpdate_at() {
		return update_at;
	}

	public void setUpdate_at(Timestamp update_at) {
		this.update_at = new Timestamp(update_at.getTime() * 1000);
	}

	public Timestamp getExecute_at() {
		return execute_at;
	}

	public void setExecute_at(Timestamp execute_at) {
		this.execute_at = new Timestamp(execute_at.getTime() * 1000);;
	}

	public Timestamp getComplete_at() {
		return complete_at;
	}

	public void setComplete_at(Timestamp complete_at) {
		this.complete_at = complete_at;
	}

	public Integer getTp_task() {
		return tp_task;
	}

	public void setTp_task(Integer tp_task) {
		this.tp_task = tp_task;
	}

	public Integer getTp_wayline() {
		return tp_wayline;
	}

	public void setTp_wayline(Integer tp_wayline) {
		this.tp_wayline = tp_wayline;
	}

	public Integer getProgress() {
		return progress;
	}

	public void setProgress(Integer progress) {
		this.progress = progress;
	}

	public Integer getRth() {
		return rth;
	}

	public void setRth(Integer rth) {
		this.rth = rth;
	}

	public Integer getRth_mode() {
		return rth_mode;
	}

	public void setRth_mode(Integer rth_mode) {
		this.rth_mode = rth_mode;
	}

	public Integer getRc_lost_action() {
		return rc_lost_action;
	}

	public void setRc_lost_action(Integer rc_lost_action) {
		this.rc_lost_action = rc_lost_action;
	}

	public Integer getErr_code() {
		return err_code;
	}

	public void setErr_code(Integer err_code) {
		this.err_code = err_code;
	}

	public String getReady_cond() {
		return ready_cond;
	}

	public void setReady_cond(String ready_cond) {
		this.ready_cond = ready_cond;
	}

	public String getExec_cond() {
		return exec_cond;
	}

	public void setExec_cond(String exec_cond) {
		this.exec_cond = exec_cond;
	}

	public Integer getOoc() {
		return ooc;
	}

	public void setOoc(Integer ooc) {
		this.ooc = ooc;
	}

	public String getC_step() {
		return c_step;
	}

	public void setC_step(String c_step) {
		this.c_step = c_step;
	}

	public Integer getC_wp() {
		return c_wp;
	}

	public void setC_wp(Integer c_wp) {
		this.c_wp = c_wp;
	}

	public Integer getMedia() {
		return media;
	}

	public void setMedia(Integer media) {
		this.media = media;
	}

	public String getUploadedFiles() {
		return uploadedFiles;
	}

	public void setUploadedFiles(String uploadedFiles) {
		this.uploadedFiles = uploadedFiles;
	}

	public String getGateway() {
		return gateway;
	}

	public void setGateway(String gateway) {
		this.gateway = gateway;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getChecksum() {
		return checksum;
	}

	public void setChecksum(String checksum) {
		this.checksum = checksum;
	}

	public String getFail_reason() {
		return fail_reason;
	}

	public void setFail_reason(String fail_reason) {
		this.fail_reason = fail_reason;
	}

	public String getBps() {
		return bps;
	}

	public void setBps(String bps) {
		this.bps = bps;
	}

	public Timestamp getPreExecuteTime() {
		return preExecuteTime;
	}

	public void setPreExecuteTime(Timestamp preExecuteTime) {
		this.preExecuteTime = preExecuteTime;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getWorkspace() {
		return workspace;
	}

	public void setWorkspace(String workspace) {
		this.workspace = workspace;
	}

	public String getWaylineId() {
		return waylineId;
	}

	public void setWaylineId(String waylineId) {
		this.waylineId = waylineId;
	}

	public String getWaylineName() {
		return waylineName;
	}

	public void setWaylineName(String waylineName) {
		this.waylineName = waylineName;
	}

	public String getWaylineType() {
		return waylineType;
	}

	public void setWaylineType(String waylineType) {
		this.waylineType = waylineType;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public Integer getUploadProgress() {
		return uploadProgress;
	}

	public void setUploadProgress(Integer uploadProgress) {
		this.uploadProgress = uploadProgress;
	}

}