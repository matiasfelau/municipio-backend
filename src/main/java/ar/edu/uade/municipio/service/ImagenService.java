package ar.edu.uade.municipio.service;

import ar.edu.uade.municipio.entity.Imagen;
import ar.edu.uade.municipio.repository.ImagenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ImagenService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private ImagenRepository imagenRepository;

    public List<String> subirImagenes(String entityType, Integer entityId, List<MultipartFile> files) {
        List<String> fileNames = new ArrayList<>();
        
        for (MultipartFile file : files) {
            String fileName = guardarArchivo(file);
            
            Imagen imagen = new Imagen();
            imagen.setEntityType(entityType);
            imagen.setEntityId(entityId);
            imagen.setFileName(fileName);
            imagen.setFilePath(uploadDir + "/" + entityType.toLowerCase() + "/" + fileName);
            
            imagenRepository.save(imagen);
            fileNames.add(fileName);
        }
        
        return fileNames;
    }

    private String guardarArchivo(MultipartFile file) {
        try {
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
            String fileName = UUID.randomUUID().toString() + extension;
            
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            return fileName;
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo", e);
        }
    }

    public List<String> obtenerImagenes(String entityType, Integer entityId) {
        List<Imagen> imagenes = imagenRepository.findByEntityTypeAndEntityId(entityType, entityId);
        return imagenes.stream()
                .map(Imagen::getFileName)
                .collect(Collectors.toList());
    }
}
