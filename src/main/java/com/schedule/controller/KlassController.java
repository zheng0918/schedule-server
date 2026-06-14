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

/**
 * 班级接口（路径前缀 {@code /api/klass}）。所有操作均限定为"当前用户"维度。
 *
 * <p>列表 / 详情走 join 查询，前端无需再拉一次 campus。
 */
@RestController
@RequestMapping("/klass")
@RequiredArgsConstructor
public class KlassController {

    private final KlassService klassService;

    /** 列出当前用户的全部班级（含校区名）。 */
    @GetMapping
    public ApiResponse<List<KlassVO>> list() {
        return ApiResponse.success(klassService.listByUser(UserContext.get()));
    }

    /** 新建班级。 */
    @PostMapping
    public ApiResponse<KlassVO> create(@RequestBody @Valid KlassRequest request) {
        return ApiResponse.success(klassService.create(UserContext.get(), request));
    }

    /** 修改班级。 */
    @PutMapping("/{id}")
    public ApiResponse<KlassVO> update(@PathVariable long id, @RequestBody @Valid KlassRequest request) {
        return ApiResponse.success(klassService.update(UserContext.get(), id, request));
    }

    /** 删除班级。班级下仍有课表时返回 KLASS_IN_USE。 */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable long id) {
        klassService.delete(UserContext.get(), id);
        return ApiResponse.success(null);
    }
}
