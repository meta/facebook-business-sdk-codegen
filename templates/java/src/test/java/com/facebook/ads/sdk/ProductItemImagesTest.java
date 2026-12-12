/*
 * Copyright (c) Meta Platforms, Inc. and affiliates.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.facebook.ads.sdk;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.util.Arrays;
import org.junit.Test;

public class ProductItemImagesTest {
  @Test
  public void imageArraysRemainPartOfTheProduct() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    String json = "{\"id\":\"123\",\"images\":[\"https://example.com/one.jpg\",\"https://example.com/two.jpg\"]}";
    APINodeList<ProductItem> products = ProductItem.parseResponse(json, context, (APIRequest) null, "header");
    assertEquals(1, products.size());
    assertEquals("123", products.head().getFieldId());
    assertEquals(Arrays.asList("https://example.com/one.jpg", "https://example.com/two.jpg"), products.head().getFieldImages());
    APINodeList<ProductItem> withoutImages = ProductItem.parseResponse("{\"id\":\"123\",\"images\":null}", context, (APIRequest) null, "header");
    assertNull(withoutImages.head().getFieldImages());
  }

  @Test
  public void imageObjectEnvelopesStillParse() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    APINodeList<ProductItem> products = ProductItem.parseResponse(
        "{\"images\":{\"hash\":{\"id\":\"123\",\"images\":[\"https://example.com/one.jpg\"]}}}", context, (APIRequest) null, "header");
    assertEquals(1, products.size());
    assertEquals("123", products.head().getFieldId());
  }
}
