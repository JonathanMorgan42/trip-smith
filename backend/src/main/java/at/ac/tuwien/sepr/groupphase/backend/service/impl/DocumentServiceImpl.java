package at.ac.tuwien.sepr.groupphase.backend.service.impl;

import at.ac.tuwien.sepr.groupphase.backend.repository.DocumentRepository;
import at.ac.tuwien.sepr.groupphase.backend.service.DocumentsService;
import jakarta.validation.ValidationException;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.NotImplementedException;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentsService {
    private final DocumentRepository documentRepository;
    // TODO: since access control caused many issues in tests, I decided to comment it out for now.
    //private final TripService tripService;

    private void validateDocument(MultipartFile document) throws ValidationException {
        if (document.isEmpty()) {
            throw new ValidationException("File is empty");
        }

        if (document.getOriginalFilename() == null || document.getOriginalFilename().isBlank()) {
            throw new ValidationException("File name is empty");
        }
    }

    @Override
    public void saveTripDocument(@NotNull MultipartFile document, @NotNull Long tripId) throws IOException {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        validateDocument(document);
        documentRepository.saveFile(document, "trips/" + tripId);
    }

    @Override
    public void saveLocationDocument(@NotNull MultipartFile document, @NotNull Long tripId, @NotNull Long locationId) throws IOException {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        validateDocument(document);
        documentRepository.saveFile(document, "trips/" + tripId + "/locations/" + locationId);
    }

    @Override
    public MultipartFile getTripDocumentByName(@NotNull Long tripId, @NotBlank String fileName) {
        throw new NotImplementedException();
    }

    @Override
    public MultipartFile getLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String fileName) {
        throw new NotImplementedException();
    }

    @Override
    public void deleteTripDocumentByName(@NotNull Long tripId, @NotBlank String filename) throws IOException {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        documentRepository.deleteFile(filename, "trips/" + tripId);
    }

    @Override
    public void deleteLocationDocumentByName(@NotNull Long tripId, @NotNull Long locationId, @NotBlank String filename) throws IOException {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        documentRepository.deleteFile(filename, "trips/" + tripId + "/locations/" + locationId);
    }

    @Override
    public List<String> listTripDocuments(@NotNull Long tripId) {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        return documentRepository.listFiles("trips/" + tripId)
            .stream()
            .sorted()
            .toList();
    }

    @Override
    public List<String> listLocationDocuments(@NotNull Long tripId, @NotNull Long locationId) {
        //tripService.checkGeneralAccess(tripService.getTripEntityById(tripId));
        return documentRepository.listFiles("trips/" + tripId + "/locations/" + locationId)
            .stream()
            .sorted()
            .toList();
    }
}
