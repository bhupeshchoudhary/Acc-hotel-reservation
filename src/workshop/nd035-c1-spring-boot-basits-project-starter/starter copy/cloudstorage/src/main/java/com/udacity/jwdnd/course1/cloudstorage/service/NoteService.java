package com.udacity.jwdnd.course1.cloudstorage.service;

import com.udacity.jwdnd.course1.cloudstorage.mapper.NoteMapper;
import com.udacity.jwdnd.course1.cloudstorage.model.Note;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    private final NoteMapper noteMapper;

    public NoteService(NoteMapper noteMapper) {
        this.noteMapper = noteMapper;
    }

    public List<Note> getNotesByUserId(Integer userid) {
        return noteMapper.getNotesByUserId(userid);
    }

    public Note getNoteById(Integer noteid) {
        return noteMapper.getNoteById(noteid);
    }

    public int createNote(Note note) {
        return noteMapper.insert(note);
    }

    public int updateNote(Note note) {
        return noteMapper.update(note);
    }

    public int deleteNote(Integer noteid, Integer userid) {
        return noteMapper.delete(noteid, userid);
    }
}
