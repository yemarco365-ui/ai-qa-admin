package com.ai.knowledge.utils;

import com.ai.knowledge.config.CosClientConfig;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.GetObjectRequest;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;

@Component
public class CosManager {

    @Resource
    private COSClient cosClient;
    
    @Resource
    private CosClientConfig cosClientConfig;

    /**
     * 上传对象
     *
     * @param key  唯一键
     * @param file 文件
     */
    public PutObjectResult putObject(String key, File file) {
        PutObjectRequest putObjectRequest = new PutObjectRequest(cosClientConfig.getBucketName(), key, file);
        return cosClient.putObject(putObjectRequest);
    }

    /**
     * 下载对象
     *
     * @param key 唯一键
     */
    public COSObject getObject(String key) {
        GetObjectRequest getObjectRequest = new GetObjectRequest(cosClientConfig.getBucketName(), key);
        return cosClient.getObject(getObjectRequest);
    }

    /**
     * 删除对象
     *
     * @param key 唯一键
     */
    public void deleteObject(String key) {
        cosClient.deleteObject(cosClientConfig.getBucketName(), key);
    }
    
    /**
     * 构建文件访问URL
     */
    public String buildFileUrl(String objectKey) {
        if (cosClientConfig.getDomain() != null && !cosClientConfig.getDomain().isEmpty()) {
            return cosClientConfig.getDomain() + "/" + objectKey;
        } else {
            return "https://" + cosClientConfig.getBucketName() + ".cos." + cosClientConfig.getRegion() + ".myqcloud.com/" + objectKey;
        }
    }
}
