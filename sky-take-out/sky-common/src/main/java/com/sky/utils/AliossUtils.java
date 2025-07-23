package com.sky.utils;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.common.auth.CredentialsProviderFactory;
import com.aliyun.oss.common.auth.EnvironmentVariableCredentialsProvider;
import com.aliyun.oss.common.comm.SignVersion;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import com.aliyuncs.exceptions.ClientException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Component
public class AliossUtils {
    @Autowired
    private AliossProperties properties;
    private EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
    public AliossUtils() throws ClientException {
    }
    public String upload(MultipartFile file) throws IOException {
        String endpoint=properties.getEndpoint();
        //EnvironmentVariableCredentialsProvider credentialsProvider=properties.getCredentialsProvider();
        String region=properties.getRegion();
        String bucketName=properties.getBucketName();
        String folder = properties.getFolder();
        // 创建OSSClient实例。
        // 当OSSClient实例不再使用时，调用shutdown方法以释放资源。
        ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
        clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);
        OSS ossClient = OSSClientBuilder.create()
                .endpoint(endpoint)
                .credentialsProvider(credentialsProvider)
                .clientConfiguration(clientBuilderConfiguration)
                .region(region)
                .build();
        InputStream inputStream = file.getInputStream();
            //避免文件重复
        String originalFilename = file.getOriginalFilename();
        String fileName = folder+ UUID.randomUUID().toString()+ originalFilename.substring(originalFilename.lastIndexOf("."));
        // 创建PutObjectRequest对象。
        PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, fileName, inputStream);
        // 创建PutObject请求。
        PutObjectResult result = ossClient.putObject(putObjectRequest);
        //文件访问路径
        String url=endpoint.split("//")[0]+"//"+bucketName+"."+endpoint.split("//")[1]+ "/" + fileName;
        System.out.println(url);
        return url;
    }

// Endpoint以华东1（杭州）为例，其它Region请按实际情况填写。

    /*@Value("${aliyun.oss.endpoint}")
    private String endpoint;// = "https://oss-cn-hangzhou.aliyuncs.com";
    // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
    private EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
    // 填写Bucket名称，例如examplebucket。

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;// = "web-tlias-hzt";
    // 填写Object完整路径，完整路径中不能包含Bucket名称，例如exampledir/exampleobject.txt。
    //String objectName = "1.png";
    // 填写本地文件的完整路径，例如D:\\localpath\\examplefile.txt。
    // 如果未指定本地路径，则默认从示例程序所属项目对应本地路径中上传文件流。
    //String filePath= "C:\\Users\\huzer\\Pictures\\Camera Roll\\屏幕截图 2024-07-13 163429.png";
    // 填写Bucket所在地域。以华东1（杭州）为例，Region填写为cn-hangzhou。

    @Value("${aliyun.oss.region}")
    private String region ;//= "cn-hangzhou";
*/
}
