
package com.jeevan.smart_notes_api.notes.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;

import com.jeevan.smart_notes_api.ai.service.VectorStoreService;
import com.jeevan.smart_notes_api.auth.entity.User;
import com.jeevan.smart_notes_api.auth.repository.UserRepository;

import com.jeevan.smart_notes_api.ai.service.AiService;
import com.jeevan.smart_notes_api.common.exception.ResourceNotFoundException;
import com.jeevan.smart_notes_api.document.extractor.FileExtractor;

import com.jeevan.smart_notes_api.notes.dto.request.NoteRequest;
import com.jeevan.smart_notes_api.notes.dto.response.NoteResponse;
import com.jeevan.smart_notes_api.notes.entity.Note;
import com.jeevan.smart_notes_api.notes.repository.NoteRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class NoteService {

    private static final String UPLOAD_DIRECTORY = "uploads";
    private final VectorStoreService vectorStoreService;
    private static final long MAX_FILE_SIZE =
            10 * 1024 * 1024;
    private final NoteVersionService noteVersionService;
    private static final List<String> ALLOWED_SORT_FIELDS =
            List.of("id", "title", "createdAt");

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final AiService aiService;

    public NoteService(
            NoteRepository noteRepository,
            UserRepository userRepository,
            AiService aiService,
            VectorStoreService vectorStoreService,
            NoteVersionService noteVersionService
    ) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.aiService = aiService;
        this.vectorStoreService = vectorStoreService;
        this.noteVersionService = noteVersionService;
    }
    // CREATE NOTE
    public Note create(NoteRequest request, String email) {

        User user = getUser(email);

        Note note = new Note();
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
        note.setUser(user);

        Note savedNote = noteRepository.save(note);

        vectorStoreService.replaceNote(
                savedNote.getId(),
                user.getId(),
                savedNote.getTitle(),
                savedNote.getContent()
        );

        return savedNote;
    }

    // GET ALL NOTES
    @Transactional(readOnly = true)
    public List<NoteResponse> getAll(String email) {

        return noteRepository.findByUserEmail(email)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // GET NOTE BY ID
    @Transactional(readOnly = true)
    public NoteResponse getById(Long id, String email) {

        Note note = getUserNote(id, email);

        return mapToResponse(note);
    }

    // UPDATE NOTE
    public Note update(
            Long id,
            NoteRequest request,
            String email
    ) {

        Note note = noteRepository
                .findByIdAndUserEmailForUpdate(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Note not found")
                );

        String newTitle = request.getTitle().trim();
        String newContent = request.getContent().trim();

        boolean changed =
                !note.getTitle().equals(newTitle)
                        || !java.util.Objects.equals(
                        note.getContent(), newContent
                );

        if (!changed) {
            return note;
        }

        // Save the old state before modifying the entity.
        noteVersionService.createSnapshot(note);

        note.setTitle(newTitle);
        note.setContent(newContent);

        Note updatedNote = noteRepository.save(note);

        // Keep your existing vector replacement logic here.
        vectorStoreService.replaceNote(
                updatedNote.getId(),
                updatedNote.getUser().getId(),
                updatedNote.getTitle(),
                updatedNote.getContent()
        );

        return updatedNote;
    }
    // DELETE NOTE
    public void delete(Long id, String email) {

        Note note = getUserNote(id, email);

        vectorStoreService.deleteNote(
                note.getId(),
                note.getUser().getId()
        );

        noteRepository.delete(note);
    }
    // SEARCH BY TITLE
    @Transactional(readOnly = true)
    public List<NoteResponse> search(
            String title,
            String email
    ) {

        if (title == null || title.isBlank()) {
            return getAll(email);
        }

        return noteRepository
                .findByUserEmailAndTitleContainingIgnoreCase(
                        email,
                        title.trim()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // PAGINATION
    @Transactional(readOnly = true)
    public Page<NoteResponse> getNotes(
            int page,
            int size,
            String email
    ) {

        validatePagination(page, size);

        return noteRepository.findByUserEmail(
                        email,
                        PageRequest.of(page, size)
                )
                .map(this::mapToResponse);
    }

    // SORT NOTES
    @Transactional(readOnly = true)
    public List<NoteResponse> sort(
            String field,
            String email
    ) {

        validateSortField(field);

        return noteRepository.findByUserEmail(
                        email,
                        Sort.by(Sort.Direction.ASC, field)
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // PAGINATION + SORTING
    @Transactional(readOnly = true)
    public Page<NoteResponse> paginationSort(
            int page,
            int size,
            String field,
            String email
    ) {

        validatePagination(page, size);
        validateSortField(field);

        return noteRepository.findByUserEmail(
                        email,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.ASC, field)
                        )
                )
                .map(this::mapToResponse);
    }

    // FILTER BY TITLE OR CONTENT
    @Transactional(readOnly = true)
    public List<NoteResponse> filter(
            String keyword,
            String email
    ) {

        if (keyword == null || keyword.isBlank()) {
            return getAll(email);
        }

        return noteRepository.searchNotes(
                        email,
                        keyword.trim()
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // LATEST NOTES
    @Transactional(readOnly = true)
    public List<NoteResponse> latestNotes(String email) {

        return noteRepository.findByUserEmail(
                        email,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // MY NOTES
    @Transactional(readOnly = true)
    public List<NoteResponse> myNotes(String email) {

        return getAll(email);
    }

    // UPLOAD PDF AND GENERATE AI SUMMARY
    public String uploadAndSummarize(
            MultipartFile file,
            String email
    ) {

        validatePdf(file);

        try {

            String extractedText = FileExtractor.extractText(file);

            if (extractedText == null ||
                    extractedText.isBlank()) {

                throw new IllegalArgumentException(
                        "No readable text found in PDF"
                );
            }

            String summary = aiService.summarize(extractedText);

            if (summary == null || summary.isBlank()) {

                throw new IllegalStateException(
                        "AI summary could not be generated"
                );
            }

            User user = getUser(email);

            String originalName = getSafeFilename(
                    file.getOriginalFilename()
            );

            String storedFilename = UUID.randomUUID() + ".pdf";

            Path uploadPath = Paths.get(UPLOAD_DIRECTORY)
                    .toAbsolutePath()
                    .normalize();

            Files.createDirectories(uploadPath);

            Path destination = uploadPath
                    .resolve(storedFilename)
                    .normalize();

            if (!destination.startsWith(uploadPath)) {

                throw new IllegalArgumentException(
                        "Invalid file path"
                );
            }

            Files.copy(file.getInputStream(), destination);

            Note note = new Note();

            note.setTitle("Summary: " + originalName);
            note.setContent(summary);
            note.setUser(user);

            Note savedNote = noteRepository.save(note);

            vectorStoreService.replaceNote(
                    savedNote.getId(),
                    user.getId(),
                    savedNote.getTitle(),
                    savedNote.getContent()
            );

            return summary;

        } catch (IOException e) {

            throw new IllegalStateException(
                    "PDF processing failed",
                    e
            );
        }
    }

    // GENERATE NOTE PDF
    @Transactional(readOnly = true)
    public byte[] generateNotePdf(
            Long noteId,
            String email
    ) {

        Note note = getUserNote(noteId, email);

        try (ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            PdfWriter writer = new PdfWriter(outputStream);

            PdfDocument pdfDocument = new PdfDocument(writer);

            Document document = new Document(pdfDocument);

            try {

                document.add(
                        new Paragraph("Smart Notes")
                                .setBold()
                                .setFontSize(20)
                );

                document.add(
                        new Paragraph(
                                "Title: " + note.getTitle()
                        ).setBold()
                );

                document.add(
                        new Paragraph("Content:").setBold()
                );

                document.add(
                        new Paragraph(
                                note.getContent() == null
                                        ? ""
                                        : note.getContent()
                        )
                );

            } finally {

                document.close();
            }

            return outputStream.toByteArray();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "PDF generation failed",
                    e
            );
        }
    }

    // FIND USER
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );
    }

    // FIND USER-OWNED NOTE
    private Note getUserNote(Long id, String email) {

        return noteRepository.findByIdAndUserEmail(id, email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Note not found"
                        )
                );
    }

    // VALIDATE PAGINATION
    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }
    }

    // VALIDATE SORT FIELD
    private void validateSortField(String field) {

        if (field == null ||
                !ALLOWED_SORT_FIELDS.contains(field)) {

            throw new IllegalArgumentException(
                    "Invalid sort field"
            );
        }
    }

    // VALIDATE PDF FILE
    private void validatePdf(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please upload a PDF file"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new IllegalArgumentException(
                    "PDF size cannot exceed 10 MB"
            );
        }

        String filename = file.getOriginalFilename();

        if (filename == null ||
                !filename.toLowerCase().endsWith(".pdf")) {

            throw new IllegalArgumentException(
                    "Only PDF files are allowed"
            );
        }

        try (InputStream inputStream = file.getInputStream()) {

            byte[] signature = inputStream.readNBytes(5);

            if (!"%PDF-".equals(new String(signature))) {

                throw new IllegalArgumentException(
                        "Invalid PDF file"
                );
            }

        } catch (IOException e) {

            throw new IllegalArgumentException(
                    "Unable to read uploaded PDF",
                    e
            );
        }
    }

    // SANITIZE ORIGINAL FILENAME
    private String getSafeFilename(String filename) {

        if (filename == null || filename.isBlank()) {
            return "document.pdf";
        }

        String normalized = filename.replace("\\", "/");

        String safeName = normalized.substring(
                normalized.lastIndexOf('/') + 1
        );

        safeName = safeName.replaceAll(
                "[\\p{Cntrl}]",
                ""
        );

        return safeName.isBlank()
                ? "document.pdf"
                : safeName;
    }

    // ENTITY TO RESPONSE DTO
    private NoteResponse mapToResponse(Note note) {

        NoteResponse response = new NoteResponse();

        response.setId(note.getId());
        response.setTitle(note.getTitle());
        response.setContent(note.getContent());
        response.setCreatedAt(note.getCreatedAt());

        return response;
    }
}
