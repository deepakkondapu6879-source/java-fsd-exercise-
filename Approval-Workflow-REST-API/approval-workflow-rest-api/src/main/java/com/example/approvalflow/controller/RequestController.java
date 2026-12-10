package com.example.approvalflow.controller;
import com.example.approvalflow.common.ApiResponse; import com.example.approvalflow.dto.*; import com.example.approvalflow.service.RequestService;
import jakarta.validation.Valid; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/requests")
public class RequestController { private final RequestService service; public RequestController(RequestService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ApiResponse<RequestResponseDto> create(@Valid @RequestBody CreateRequestDto dto){return ApiResponse.success("Request created",service.create(dto));}
 @GetMapping public ApiResponse<List<RequestResponseDto>> list(){return ApiResponse.success("Requests retrieved",service.list());}
 @GetMapping("/{id}") public ApiResponse<RequestResponseDto> get(@PathVariable String id){return ApiResponse.success("Request retrieved",service.get(id));}
 @GetMapping("/by-user/{userId}") public ApiResponse<List<RequestResponseDto>> byUser(@PathVariable String userId){return ApiResponse.success("User requests retrieved",service.byUser(userId));}
 @PostMapping("/{id}/submit") public ApiResponse<RequestResponseDto> submit(@PathVariable String id,@Valid @RequestBody SubmitRequestDto dto){return ApiResponse.success("Request submitted",service.submit(id,dto));}
 @PostMapping("/{id}/approve") public ApiResponse<RequestResponseDto> approve(@PathVariable String id,@Valid @RequestBody RequestDecisionDto dto){return ApiResponse.success("Request approved",service.approve(id,dto));}
 @PostMapping("/{id}/reject") public ApiResponse<RequestResponseDto> reject(@PathVariable String id,@Valid @RequestBody RequestDecisionDto dto){return ApiResponse.success("Request rejected",service.reject(id,dto));}
 @PostMapping("/{id}/escalate") public ApiResponse<RequestResponseDto> escalate(@PathVariable String id,@RequestParam String reviewerUserId){return ApiResponse.success("Request escalated",service.escalate(id,reviewerUserId));}
 @PostMapping("/{id}/close") public ApiResponse<RequestResponseDto> close(@PathVariable String id,@RequestParam String userId){return ApiResponse.success("Request closed",service.close(id,userId));}
 @PostMapping("/{id}/archive") public ApiResponse<RequestResponseDto> archive(@PathVariable String id){return ApiResponse.success("Request archived",service.archive(id));}
 @DeleteMapping("/{id}") public ApiResponse<RequestResponseDto> delete(@PathVariable String id){return ApiResponse.success("Request soft-deleted",service.softDelete(id));}
}
