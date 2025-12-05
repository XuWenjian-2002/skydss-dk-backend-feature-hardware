package com.skydss.flightcontrol.service;

import com.skydss.flightcontrol.domain.request.MegaphoneRequest;
import org.springframework.web.multipart.MultipartFile;

public interface IMegaphoneService {

    String shout(MegaphoneRequest request);

    String replay(String sn);

    String stop(String sn);

    String mode(String sn, Boolean mode);

    String volume(String sn, Integer volume);

    String audio(String sn, MultipartFile audio);
}