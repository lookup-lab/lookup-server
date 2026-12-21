package com.lookup.server.adapter.out.persistence.config;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

@Getter
@MappedSuperclass
public abstract class BaseEntity extends BaseTimeEntity {

  @CreatedBy
  @Column(updatable = false, length = 100)
  private String createdBy;

  @LastModifiedBy
  @Column(length = 100)
  private String updatedBy;
}
