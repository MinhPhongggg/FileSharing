package com.example.filesharing.controller;

import com.example.filesharing.dto.WorkspaceDtos.*;
import com.example.filesharing.model.*;
import com.example.filesharing.repository.*;
import com.example.filesharing.service.WorkspaceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    private final WorkspaceRepository wsRepo;
    private final WorkspaceMemberRepository memberRepo;
    private final UserRepository userRepo; // đã có khi làm auth
    private final WorkspaceService wsService;

    public WorkspaceController(WorkspaceRepository wsRepo, WorkspaceMemberRepository memberRepo,
                               UserRepository userRepo, WorkspaceService wsService) {
        this.wsRepo = wsRepo; this.memberRepo = memberRepo; this.userRepo = userRepo; this.wsService = wsService;
    }

    @PostMapping
    public Workspace create(@AuthenticationPrincipal UserDetails me, @RequestBody CreateReq req) {
        var owner = userRepo.findByEmail(me.getUsername()).orElseThrow();
        Workspace ws = new Workspace();
        ws.setName(req.name == null ? "My Space" : req.name);
        ws.setOwnerId(owner.getId());
        ws = wsRepo.save(ws);

        WorkspaceMember m = new WorkspaceMember();
        m.setWorkspaceId(ws.getId()); m.setUserId(owner.getId()); m.setRole("OWNER");
        memberRepo.save(m);
        return ws;
    }

    @PostMapping("/{id}/members")
    public WorkspaceMember addMember(@AuthenticationPrincipal UserDetails me,
                                     @PathVariable Long id, @RequestBody MemberAddReq req) {
        var owner = userRepo.findByEmail(me.getUsername()).orElseThrow();
        var ws = wsRepo.findById(id).orElseThrow();
        if (!ws.getOwnerId().equals(owner.getId())) throw new RuntimeException("Only owner can add members");

        var user = userRepo.findByEmail(req.email).orElseThrow(() -> new RuntimeException("User not found"));
        WorkspaceMember m = new WorkspaceMember();
        m.setWorkspaceId(id); m.setUserId(user.getId());
        m.setRole((req.role == null || req.role.isBlank()) ? "VIEWER" : req.role);
        return memberRepo.save(m);
    }

    @GetMapping
    public List<Workspace> myWorkspaces(@AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails me) {
        var user = userRepo.findByEmail(me.getUsername()).orElseThrow();
        var ms = memberRepo.findByUserId(user.getId());
        var ids = ms.stream().map(m -> m.getWorkspaceId()).toList();
        return wsRepo.findAllById(ids);
}

}
