package server.api;

import commons.File;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import server.database.FileRepository;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("api/files")
public class FileController {

    @Autowired
    private FileRepository fileRepository;

    @PostMapping
    public File createFile(File file) {
        return fileRepository.save(file);
    }

    @GetMapping
    public List<File> getAllFiles() {
        return fileRepository.findAll();
    }

    @GetMapping("/{id}")
    public Optional<File> getFile(@PathVariable long id) {
        return fileRepository.findById(id);
    }

    @DeleteMapping("/{id}")
    public void deleteFileById(@PathVariable Long id) {
        fileRepository.deleteById(id);
    }
}