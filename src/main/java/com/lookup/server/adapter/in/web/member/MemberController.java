package com.lookup.server.adapter.in.web.member;

import com.lookup.server.application.port.in.member.MemberAvailabilityChecker;
import com.lookup.server.application.port.in.member.MemberRegistrar;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/members")
@RequiredArgsConstructor
class MemberController {

  private final MemberRegistrar memberRegistrar;
  private final MemberAvailabilityChecker memberAvailabilityChecker;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @ResponseStatus(HttpStatus.CREATED)
  MemberResponse register(@Valid @RequestPart("request") RegisterMemberRequest request,
      @RequestPart(value = "profileImage", required = false) MultipartFile profileImage)
      throws IOException {
    // 파일을 고르지 않은 폼은 빈 파트를 보낼 수 있으므로 사진이 없는 것으로 본다.
    byte[] image = profileImage == null || profileImage.isEmpty() ? null : profileImage.getBytes();
    return MemberResponse.from(memberRegistrar.register(request.toCommand(image)));
  }

  @GetMapping("/login-id-availability")
  AvailabilityResponse loginIdAvailability(
      @RequestParam("loginId") @Pattern(regexp = RegisterMemberRequest.LOGIN_ID_PATTERN)
      String loginId) {
    return new AvailabilityResponse(memberAvailabilityChecker.isLoginIdAvailable(loginId));
  }

  @GetMapping("/nickname-availability")
  AvailabilityResponse nicknameAvailability(
      @RequestParam("nickname") @Pattern(regexp = RegisterMemberRequest.NICKNAME_PATTERN)
      String nickname) {
    return new AvailabilityResponse(memberAvailabilityChecker.isNicknameAvailable(nickname));
  }
}
