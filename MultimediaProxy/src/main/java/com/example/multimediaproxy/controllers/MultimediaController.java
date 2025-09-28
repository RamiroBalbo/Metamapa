package com.example.multimediaproxy.controllers;

import com.example.multimediaproxy.services.IMultimediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/multimedia")
public class MultimediaController {

    @Autowired
    private IMultimediaService multimediaService;

    @PostMapping()
    public ResponseEntity<List<String>> uploadFile(@RequestParam("file") List<MultipartFile> files) {
        List<String> result = multimediaService.create(files);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping()
    public ResponseEntity<?> deleteAllFiles(@RequestBody List<String> paths) {
        multimediaService.delete(paths);
        return ResponseEntity.ok().build();
    }
}