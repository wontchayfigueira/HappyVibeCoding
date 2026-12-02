package com.happyvibe.service;

import com.happyvibe.model.Board;
import com.happyvibe.repository.BoardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BoardService {
    private final BoardRepository boards;
    private final AppSession session;

    public BoardService(BoardRepository boards, AppSession session) {
        this.boards = boards;
        this.session = session;
    }

    public Board createBoard(String name) {
        String clean = name == null ? "" : name.trim();
        if (clean.isEmpty() || clean.length() > 80) {
            throw new IllegalArgumentException("Board name must be 1 to 80 characters.");
        }
        long ownerId = session.currentUser().id();
        long boardId = boards.create(clean, ownerId);
        return boards.findById(boardId).orElseThrow();
    }

    @Transactional
    public void deleteBoard(long boardId) {
        requireOwner(boardId);
        boards.delete(boardId);
    }

    public List<Board> myBoards() {
        return boards.findForUser(session.currentUser().id());
    }

    public void requireMember(long boardId) {
        if (!boards.isMember(boardId, session.currentUser().id())) {
            throw new IllegalStateException("You are not a member of this board.");
        }
    }

    public void requireOwner(long boardId) {
        if (!boards.isOwner(boardId, session.currentUser().id())) {
            throw new IllegalStateException("Only the board owner can do this.");
        }
    }

    public boolean currentUserIsOwner(long boardId) {
        return boards.isOwner(boardId, session.currentUser().id());
    }
}
