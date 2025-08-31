package com.udacity.jwdnd.course1.cloudstorage.controller;

import com.udacity.jwdnd.course1.cloudstorage.model.*;
import com.udacity.jwdnd.course1.cloudstorage.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
public class HomeController {

    private final FileService fileService;
    private final NoteService noteService;
    private final CredentialService credentialService;
    private final UserService userService;

    public HomeController(FileService fileService, NoteService noteService, 
                        CredentialService credentialService, UserService userService) {
        this.fileService = fileService;
        this.noteService = noteService;
        this.credentialService = credentialService;
        this.userService = userService;
    }

    @GetMapping("/home")
    public String homeView(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        model.addAttribute("files", fileService.getFilesByUserId(user.getUserid()));
        model.addAttribute("notes", noteService.getNotesByUserId(user.getUserid()));
        model.addAttribute("credentials", credentialService.getCredentialsByUserId(user.getUserid()));
        
        // Add empty objects for forms
        model.addAttribute("note", new Note());
        model.addAttribute("credential", new Credential());
        
        return "home";
    }

    // File operations
    @PostMapping("/home/file-upload")
    public String uploadFile(Authentication authentication, @RequestParam("fileUpload") MultipartFile fileUpload, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        String uploadError = null;
        
        if (fileUpload.isEmpty()) {
            uploadError = "Please select a file to upload.";
        }
        
        if (uploadError == null && !fileService.isFileNameAvailable(fileUpload.getOriginalFilename(), user.getUserid())) {
            uploadError = "The file already exists.";
        }
        
        if (uploadError == null) {
            try {
                fileService.uploadFile(fileUpload, user.getUserid());
                redirectAttributes.addAttribute("success", "File uploaded successfully!");
            } catch (IOException e) {
                uploadError = "There was an error uploading the file. Please try again.";
            }
        }
        
        if (uploadError != null) {
            redirectAttributes.addAttribute("error", uploadError);
        }
        
        return "redirect:/result";
    }

    @GetMapping("/home/file-delete/{fileId}")
    public String deleteFile(Authentication authentication, @PathVariable Integer fileId, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        fileService.deleteFile(fileId, user.getUserid());
        redirectAttributes.addAttribute("success", "File deleted successfully!");
        
        return "redirect:/result";
    }

    // Note operations
    @PostMapping("/home/note")
    public String createOrUpdateNote(Authentication authentication, @ModelAttribute Note note, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        note.setUserid(user.getUserid());
        
        if (note.getNoteid() == null) {
            noteService.createNote(note);
            redirectAttributes.addAttribute("success", "Note created successfully!");
        } else {
            noteService.updateNote(note);
            redirectAttributes.addAttribute("success", "Note updated successfully!");
        }
        
        return "redirect:/result";
    }

    @GetMapping("/home/note-delete/{noteId}")
    public String deleteNote(Authentication authentication, @PathVariable Integer noteId, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        noteService.deleteNote(noteId, user.getUserid());
        redirectAttributes.addAttribute("success", "Note deleted successfully!");
        
        return "redirect:/result";
    }

    // Credential operations
    @PostMapping("/home/credential")
    public String createOrUpdateCredential(Authentication authentication, @ModelAttribute Credential credential, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        credential.setUserid(user.getUserid());
        
        if (credential.getCredentialid() == null) {
            credentialService.createCredential(credential);
            redirectAttributes.addAttribute("success", "Credential created successfully!");
        } else {
            credentialService.updateCredential(credential);
            redirectAttributes.addAttribute("success", "Credential updated successfully!");
        }
        
        return "redirect:/result";
    }

    @GetMapping("/home/credential-delete/{credentialId}")
    public String deleteCredential(Authentication authentication, @PathVariable Integer credentialId, RedirectAttributes redirectAttributes) {
        String username = authentication.getName();
        User user = userService.getUser(username);
        
        credentialService.deleteCredential(credentialId, user.getUserid());
        redirectAttributes.addAttribute("success", "Credential deleted successfully!");
        
        return "redirect:/result";
    }
}
