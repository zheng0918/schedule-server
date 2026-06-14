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

/**
 * 校区接口（路径前缀 {@code /api/campus}）。所有操作均限定为"当前用户"维度。
 */
@RestController
@RequestMapping("/campus")
@RequiredArgsConstructor
public class CampusController {

    private final CampusService campusService;

    /** 列出当前用户的全部校区，按 id 升序。 */
    @GetMapping
    public ApiResponse<List<CampusVO>> list() {
        return ApiResponse.success(campusService.listByUser(UserContext.get()));
    }

    /** 新建校区。同名校区由 DB 唯一键拦截，业务层翻译成 NAME_DUPLICATE。 */
    @PostMapping
    public ApiResponse<CampusVO> create(@RequestBody @Valid CampusRequest request) {
        return ApiResponse.success(campusService.create(UserContext.get(), request));
    }

    /** 修改校区。 */
    @PutMapping("/{id}")
    public ApiResponse<CampusVO> update(@PathVariable long id, @RequestBody @Valid CampusRequest request) {
        return ApiResponse.success(campusService.update(UserContext.get(), id, request));
    }

    /** 删除校区。校区下仍有班级时返回 CAMPUS_IN_USE。 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        campusService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
