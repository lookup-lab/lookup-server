package com.lookup.server.adapter.out.file.member;

import com.lookup.server.domain.member.InvalidProfileImageException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

/** 파일명이나 Content-Type을 믿지 않고 내용으로 형식을 판별한 뒤, 다시 인코딩해 메타데이터와 덧붙은 데이터를 없앤다. */
@Component
class ProfileImageSanitizer {

  private static final int MAX_SOURCE_PIXELS_PER_SIDE = 4096;
  private static final int MAX_OUTPUT_PIXELS_PER_SIDE = 512;

  record SanitizedImage(byte[] content, String extension) {}

  private record Header(String extension, int longerSide) {}

  SanitizedImage sanitize(byte[] image) {
    try {
      Header header = readHeader(image);
      // 작은 사진은 키우지 않는다. EXIF 회전 정보는 Thumbnailator가 픽셀에 반영한다.
      int size = Math.min(header.longerSide(), MAX_OUTPUT_PIXELS_PER_SIDE);
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      Thumbnails.of(new ByteArrayInputStream(image))
          .size(size, size)
          .outputFormat(header.extension())
          .toOutputStream(out);
      return new SanitizedImage(out.toByteArray(), header.extension());
    } catch (InvalidProfileImageException e) {
      throw e;
    } catch (IOException | RuntimeException e) {
      // 손상된 이미지는 디코더에 따라 IOException이 아닌 런타임 예외로도 드러난다.
      throw new InvalidProfileImageException(e);
    }
  }

  /** 전체를 디코딩하기 전에 헤더만 읽어 형식과 크기를 확인한다(압축 폭탄 방지). */
  private Header readHeader(byte[] image) throws IOException {
    try (ImageInputStream in = new MemoryCacheImageInputStream(new ByteArrayInputStream(image))) {
      Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
      if (!readers.hasNext()) {
        throw new InvalidProfileImageException();
      }
      ImageReader reader = readers.next();
      try {
        String extension = switch (reader.getFormatName().toLowerCase(Locale.ROOT)) {
          case "jpeg" -> "jpg";
          case "png" -> "png";
          default -> throw new InvalidProfileImageException();
        };
        reader.setInput(in);
        int longerSide = Math.max(reader.getWidth(0), reader.getHeight(0));
        if (longerSide > MAX_SOURCE_PIXELS_PER_SIDE) {
          throw new InvalidProfileImageException();
        }
        return new Header(extension, longerSide);
      } finally {
        reader.dispose();
      }
    }
  }
}
