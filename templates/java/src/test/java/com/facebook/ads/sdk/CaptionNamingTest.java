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
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import org.junit.Test;

public class CaptionNamingTest {
  @Test
  public void correctlyCasedAndExistingBuildersUseTheSameEndpoint() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    APIRequest.IRequestExecutor previous = APIRequest.getExecutor();
    APIRequest.IRequestExecutor executor = mock(APIRequest.IRequestExecutor.class);
    String url = "https://graph.facebook.com/" + context.getVersion() + "/123/captions";
    when(executor.execute(eq("POST"), eq(url), anyMap(), eq(context)))
        .thenReturn(new APIRequest.ResponseWrapper("{\"id\":\"123\"}", "header"));
    APIRequest.changeRequestExecutor(executor);
    try {
      AdVideo video = new AdVideo("123", context);
      AdVideo.APIRequestCreateCaption corrected = video.createCaption()
          .setDefaultLocale("en_US").setLocalesToDelete(Collections.singletonList("fr_FR"))
          .setParam("captions_file", "captions.srt").requestAllFields();
      AdVideo.APIRequestCreateCapTIOn existing = video.createCapTIOn()
          .setDefaultLocale("en_US").setLocalesToDelete(Collections.singletonList("fr_FR"))
          .setParam("captions_file", "captions.srt").requestAllFields();
      assertEquals("123", corrected.execute().getFieldId());
      assertEquals("123", existing.execute().getFieldId());
      assertEquals(existing.getBatchModeRequestInfo().body, corrected.getBatchModeRequestInfo().body);
    } finally {
      APIRequest.changeRequestExecutor(previous);
    }
  }
}
