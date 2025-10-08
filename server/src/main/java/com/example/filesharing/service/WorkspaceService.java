package com.example.filesharing.service;

import com.example.filesharing.model.*;
import com.example.filesharing.repository.*;
import org.springframework.stereotype.Service;

@Service
public class WorkspaceService {
    private final WorkspaceRepository wsRepo;
    private final WorkspaceMemberRepository memberRepo;

    public WorkspaceService(WorkspaceRepository wsRepo, WorkspaceMemberRepository memberRepo) {
        this.wsRepo = wsRepo; this.memberRepo = memberRepo;
    }

    public Workspace requireMember(Long workspaceId, Long userId) {
        var ws = wsRepo.findById(workspaceId).orElseThrow();
        var m = memberRepo.findByWorkspaceIdAndUserId(workspaceId, userId)
                .orElseThrow(() -> new RuntimeException("Not a member of workspace"));
        return ws;
    }

    public boolean canEdit(Long workspaceId, Long userId) {
        var m = memberRepo.findByWorkspaceIdAndUserId(workspaceId, userId).orElse(null);
        if (m == null) return false;
        return switch (m.getRole()) {
            case "OWNER","EDITOR" -> true;
            default -> false;
        };
    }
}
