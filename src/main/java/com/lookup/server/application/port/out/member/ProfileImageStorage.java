package com.lookup.server.application.port.out.member;

import com.lookup.server.domain.member.InvalidProfileImageException;

public interface ProfileImageStorage {

  /** 사진을 검사하고 메타데이터를 없앤 뒤 저장한다. 받을 수 없는 사진이면 {@link InvalidProfileImageException}. */
  String store(byte[] image);

  /** store가 돌려준 key의 사진을 지운다. 없으면 아무 일도 하지 않는다. */
  void delete(String key);
}
