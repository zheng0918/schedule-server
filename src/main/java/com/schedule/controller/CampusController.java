package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.CampusRequest;
import com.schedule.service.CampusService;
import com.schedule.vo.CampusVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/campus")
@RequiredArgsConstructor
public class CampusController {

    private final CampusService campusService;

    @GetMapping
    public ApiResponse<List<CampusVO>> list() {
        return ApiResponse.success(campusService.listByUser(UserContext.get()));
    }

    @PostMapping
    public ApiResponse<CampusVO> create(@RequestBody @Valid CampusRequest request) {
        return ApiResponse.success(campusService.create(UserContext.get(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<CampusVO> update(@PathVariable long id, @RequestBody @Valid CampusRequest request) {
        return ApiResponse.success(campusService.update(UserContext.get(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        campusService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
