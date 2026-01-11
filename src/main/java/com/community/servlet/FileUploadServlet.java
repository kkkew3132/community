package com.community.servlet;

import com.community.util.JsonResponse;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

/**
 * 文件上传Servlet
 */
@WebServlet(name = "FileUploadServlet", urlPatterns = {"/api/upload"})
public class FileUploadServlet extends HttpServlet {
    private static final String UPLOAD_DIRECTORY = "uploads";
    private static final int MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    private static final int MAX_REQUEST_SIZE = 50 * 1024 * 1024; // 50MB

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        if (!ServletFileUpload.isMultipartContent(req)) {
            out.print(JsonResponse.error("请求不包含文件").toJson());
            out.flush();
            return;
        }

        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIRECTORY;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            factory.setSizeThreshold(1024 * 1024);
            factory.setRepository(new File(System.getProperty("java.io.tmpdir")));

            ServletFileUpload upload = new ServletFileUpload(factory);
            upload.setFileSizeMax(MAX_FILE_SIZE);
            upload.setSizeMax(MAX_REQUEST_SIZE);
            upload.setHeaderEncoding("UTF-8");

            List<FileItem> formItems = upload.parseRequest(req);
            List<String> fileUrls = new ArrayList<>();

            for (FileItem item : formItems) {
                if (!item.isFormField()) {
                    String fileName = new File(item.getName()).getName();
                    String fileExtension = fileName.substring(fileName.lastIndexOf("."));
                    String newFileName = UUID.randomUUID().toString() + fileExtension;

                    String filePath = uploadPath + File.separator + newFileName;
                    File storeFile = new File(filePath);
                    item.write(storeFile);

                    String fileUrl = req.getContextPath() + "/" + UPLOAD_DIRECTORY + "/" + newFileName;
                    fileUrls.add(fileUrl);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("urls", fileUrls);
            out.print(JsonResponse.success("上传成功", data).toJson());

        } catch (Exception e) {
            out.print(JsonResponse.error("上传失败: " + e.getMessage()).toJson());
        }
        out.flush();
    }
}
