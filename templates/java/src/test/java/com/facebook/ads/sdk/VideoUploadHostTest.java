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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.Test;

public class VideoUploadHostTest {
  @Test
  public void allUploadPhasesUseGraphHost() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    APIRequest.IRequestExecutor previous = APIRequest.getExecutor();
    APIRequest.IRequestExecutor executor = mock(APIRequest.IRequestExecutor.class);
    String url = "https://graph.facebook.com/" + context.getVersion() + "/act_123/advideos";
    when(executor.execute(eq("POST"), eq(url), anyMap(), eq(context)))
        .thenReturn(new APIRequest.ResponseWrapper("{\"id\":\"123\"}", "header"));
    APIRequest.changeRequestExecutor(executor);
    try {
      for (String phase : new String[] {"start", "transfer", "finish"}) {
        assertEquals("123", new AdAccount("123", context).createAdVideo()
            .setUploadPhase(phase).execute().getFieldId());
      }
      verify(executor, org.mockito.Mockito.times(3))
          .execute(eq("POST"), eq(url), anyMap(), eq(context));
    } finally {
      APIRequest.changeRequestExecutor(previous);
    }
  }

  @Test
  public void explicitVideoEndpointIsPreserved() {
    APIContext context = new APIContext("https://api.example.com",
        "https://video.example.com", "v27.0", "token", null, null, false);
    assertEquals("https://video.example.com", context.getVideoEndpointBase());
  }
}
