package com.skydss.file.service;

import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.springframework.stereotype.Service;
import org.apache.hadoop.conf.Configuration;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;

//@Service
public class HdfsService {

    private final Configuration conf;

    public HdfsService() {
        conf = new Configuration();
        conf.addResource(new Path("classpath:core-site.xml"));
        conf.addResource(new Path("classpath:hdfs-site.xml"));
    }

    //上传文件到HDFS
    public boolean uploadFile(String localFilePath, String hdfsFilePath) {
        try(FileSystem fs = FileSystem.get(new URI(conf.get("fs.defaultFS")), conf)) {
            Path localPath = new Path(localFilePath);
            Path hdfsPath = new Path(hdfsFilePath);
            fs.copyFromLocalFile(localPath, hdfsPath);
            return true;
        } catch (IOException | URISyntaxException e) {
            return false;
        }
    }
    // 从 HDFS 下载文件到本地
    public boolean downloadFile(String hdfsFilePath, String localFilePath) {
        try (FileSystem fs = FileSystem.get(new URI(conf.get("fs.defaultFS")), conf)) {
            Path hdfsPath = new Path(hdfsFilePath);
            Path localPath = new Path(localFilePath);
            fs.copyToLocalFile(false, hdfsPath, localPath, true);
            return true;
        } catch (IOException | URISyntaxException e) {

            return false;
        }
    }

    // 删除 HDFS 上的文件
    public boolean deleteFile(String hdfsFilePath) {
        try (FileSystem fs = FileSystem.get(new URI(conf.get("fs.defaultFS")), conf)) {
            Path hdfsPath = new Path(hdfsFilePath);
            return fs.delete(hdfsPath, false);
        } catch (IOException | URISyntaxException e) {

            return false;
        }
    }

    // 列出 HDFS 目录下的文件和目录
    public void listFiles(String hdfsDirPath) {
        try (FileSystem fs = FileSystem.get(new URI(conf.get("fs.defaultFS")), conf)) {
            Path dirPath = new Path(hdfsDirPath);
            FileStatus[] statuses = fs.listStatus(dirPath);
            for (FileStatus status : statuses) {
                System.out.println(status.getPath().getName() + (status.isDirectory()? " (目录)" : " (文件)"));
            }
        } catch (IOException | URISyntaxException e) {

        }
    }

}
