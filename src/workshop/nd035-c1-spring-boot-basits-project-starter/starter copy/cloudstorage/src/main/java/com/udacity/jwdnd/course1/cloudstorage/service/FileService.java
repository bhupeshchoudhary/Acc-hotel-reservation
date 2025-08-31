package com.udacity.jwdnd.course1.cloudstorage.service;

import com.udacity.jwdnd.course1.cloudstorage.mapper.FileMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.File;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class FileService {

    private final FileMapper fileMapper;

    public FileService(FileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    public List<File> getFilesByUserId(Integer userid) {
        return fileMapper.getFilesByUserId(userid);
    }

    public File getFileById(Integer fileId) {
        return fileMapper.getFileById(fileId);
    }

    public boolean isFileNameAvailable(String filename, Integer userid) {
        return fileMapper.getFileCount(filename, userid) == 0;
    }

    public int uploadFile(MultipartFile multipartFile, Integer userid) throws IOException {
        File file = new File();
        file.setFilename(multipartFile.getOriginalFilename());
        file.setContenttype(multipartFile.getContentType());
        file.setFilesize(String.valueOf(multipartFile.getSize()));
        file.setUserid(userid);
        file.setFiledata(multipartFile.getBytes());
        
        return fileMapper.insert(file);
    }

    public int deleteFile(Integer fileId, Integer userid) {
        return fileMapper.delete(fileId, userid);
    }
}
