package com.schedule.controller;

import com.schedule.common.result.ApiResponse;
import com.schedule.common.util.UserContext;
import com.schedule.dto.KlassRequest;
import com.schedule.service.KlassService;
import com.schedule.vo.KlassVO;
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
@RequestMapping("/klass")
@RequiredArgsConstructor
public class KlassController {

    private final KlassService klassService;

    @GetMapping
    public ApiResponse<List<KlassVO>> list() {
        return ApiResponse.success(klassService.listByUser(UserContext.get()));
    }

    @PostMapping
    public ApiResponse<KlassVO> create(@RequestBody @Valid KlassRequest request) {
        return ApiResponse.success(klassService.create(UserContext.get(), request));
    }

    @PutMapping("/{id}")
    public ApiResponse<KlassVO> update(@PathVariable long id, @RequestBody @Valid KlassRequest request) {
        return ApiResponse.success(klassService.update(UserContext.get(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        klassService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
