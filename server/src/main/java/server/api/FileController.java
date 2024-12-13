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

    /**
     * adds a file to the filerepository database
     * @param file - the file to add
     * @return - returns the saved file
     */
    @PostMapping
    public File createFile(File file) {
        return fileRepository.save(file);
    }

    /**
     * gets all the files of the filerepository database
     * @return - returns all the files stored in the database
     */
    @GetMapping
    public List<File> getAllFiles() {
        return fileRepository.findAll();
    }

    /**
     * gets the file with id, that is saved on the filerepository database
     * @param id - the id of the file that is requested
     * @return - returns the file with the id
     */
    @GetMapping("/{id}")
    public Optional<File> getFile(@PathVariable long id) {
        return fileRepository.findById(id);
    }

    /**
     * deletes the file with id, that is saved on the filerepository database
     * @param id - the id of the file that needs to be deleted
     */
    @DeleteMapping("/{id}")
    public void deleteFileById(@PathVariable Long id) {
        fileRepository.deleteById(id);
    }
}