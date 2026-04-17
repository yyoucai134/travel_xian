package com.xian.travel.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.xian.travel.common.ApiResponse;
import com.xian.travel.dto.AllAttractionResponse;
import com.xian.travel.dto.AttractionTrafficResponse;
import com.xian.travel.service.AllAttractionService;
import com.xian.travel.service.AttractionService;

@RestController
@RequestMapping("/api/attractions/all")
public class AllAttractionsController {

    private final AllAttractionService allAttractionService;
    private final AttractionService attractionService;

    public AllAttractionsController(AllAttractionService allAttractionService,
                                    AttractionService attractionService) {
        this.allAttractionService = allAttractionService;
        this.attractionService = attractionService;
    }

    // ==================== 景点查询功能 ====================

    /**
     * 获取所有景点（从本地数据库查询）
     */
    @GetMapping
    public ApiResponse<List<AllAttractionResponse>> getAllAttractions() {
        return ApiResponse.ok(allAttractionService.getAllAttractions());
    }

    /**
     * 按区县查询景点
     */
    @GetMapping("/district")
    public ApiResponse<List<AllAttractionResponse>> getByDistrict(@RequestParam String district) {
        return ApiResponse.ok(allAttractionService.getByDistrict(district));
    }

    /**
     * 按名称查询景点
     */
    @GetMapping("/search")
    public ApiResponse<List<AllAttractionResponse>> searchByName(@RequestParam String name) {
        return ApiResponse.ok(allAttractionService.getByName(name));
    }

    /**
     * 根据ID获取景点详情
     */
    @GetMapping("/{id}")
    public ApiResponse<AllAttractionResponse> getAttractionById(@PathVariable Long id) {
        AllAttractionResponse response = allAttractionService.getById(id);
        if (response == null) {
            return ApiResponse.fail(404, "景点不存在");
        }
        return ApiResponse.ok(response);
    }

    // ==================== 人流状态查询功能 ====================

    /**
     * 获取热门景点的人流状态
     */
    @GetMapping("/hot/traffic")
    public ApiResponse<List<AttractionTrafficResponse>> getHotAttractionsTraffic() {
        // 获取热门景点
        List<AllAttractionResponse> hotAttractions = attractionService.listRanked().stream()
                .map(hot -> new AllAttractionResponse(
                        hot.id(),
                        null,                           // gaodeId
                        hot.name(),                     // name
                        null,                           // type
                        hot.address(),                  // address
                        null,                           // district
                        hot.longitude(),                // longitude
                        hot.latitude(),                 // latitude
                        null,                           // tel
                        hot.ticketPrice() != null ? hot.ticketPrice().toString() : "暂未知", // ticketPrice
                        hot.openTime(),                 // openTime
                        hot.description(),              // description
                        null                            // imageUrl (热门景点暂时没有图片)
                ))
                .toList();

        return ApiResponse.ok(allAttractionService.getTrafficStatusForHotAttractions(hotAttractions));
    }

    /**
     * 根据景点ID获取人流状态（从 all_attractions）
     */
    @GetMapping("/traffic/{id}")
    public ApiResponse<AttractionTrafficResponse> getTrafficStatusById(@PathVariable Long id) {
        AttractionTrafficResponse response = allAttractionService.getTrafficStatusById(id);
        if (response == null) {
            return ApiResponse.fail(404, "景点不存在");
        }
        return ApiResponse.ok(response);
    }

    /**
     * 按区县查询景点人流状态
     */
    @GetMapping("/traffic/district")
    public ApiResponse<List<AttractionTrafficResponse>> getTrafficStatusByDistrict(@RequestParam String district) {
        return ApiResponse.ok(allAttractionService.getTrafficStatusByDistrict(district));
    }

    /**
     * 按名称查询景点人流状态
     */
    @GetMapping("/traffic/search")
    public ApiResponse<List<AttractionTrafficResponse>> getTrafficStatusByName(@RequestParam String name) {
        return ApiResponse.ok(allAttractionService.getTrafficStatusByName(name));
    }

    /**
     * 综合查询：获取景点信息同时获取人流状态（按区县）
     */
    @GetMapping("/with-traffic/district")
    public ApiResponse<List<AttractionTrafficResponse>> getAttractionsWithTrafficByDistrict(@RequestParam String district) {
        return ApiResponse.ok(allAttractionService.getTrafficStatusByDistrict(district));
    }

    /**
     * 综合查询：获取景点信息同时获取人流状态（按名称）
     */
    @GetMapping("/with-traffic/search")
    public ApiResponse<List<AttractionTrafficResponse>> getAttractionsWithTrafficByName(@RequestParam String name) {
        return ApiResponse.ok(allAttractionService.getTrafficStatusByName(name));
    }
}