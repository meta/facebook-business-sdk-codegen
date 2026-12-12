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
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.Map;
import org.junit.Test;

public class DatePresetSerializationTest {
  @Test
  public void enumDatePresetsUseLowercaseInTransportAndBatchPayloads() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    APIRequest.IRequestExecutor previous = APIRequest.getExecutor();
    APIRequest.IRequestExecutor executor = mock(APIRequest.IRequestExecutor.class);
    when(executor.execute(eq("GET"), anyString(), anyMap(), eq(context)))
        .thenAnswer(invocation -> {
          Map<String, Object> params = invocation.getArgument(2);
          assertEquals("last_90d", params.get("date_preset"));
          String url = APIRequest.RequestHelper.constructUrlString("https://graph.facebook.com", params);
          assertTrue(url.contains("date_preset=last_90d"));
          return new APIRequest.ResponseWrapper("{\"data\":[]}", "header");
        });
    APIRequest.changeRequestExecutor(executor);
    try {
      AdAccount.APIRequestGetAds ads = new AdAccount("123", context).getAds()
          .setDatePreset(Ad.EnumDatePreset.VALUE_LAST_90D);
      ads.execute();
      assertTrue(ads.getBatchModeRequestInfo().relativeUrl.contains("date_preset=last_90d"));
      new AdAccount("123", context).getAdSets()
          .setDatePreset(AdSet.EnumDatePreset.VALUE_LAST_90D).execute();
      APIRequest request = new APIRequest(context, "123", "/", "GET", Collections.emptyList());
      request.execute(Collections.singletonMap("date_preset", Ad.EnumDatePreset.VALUE_LAST_90D));
      assertEquals("LAST_90D", AdSet.EnumDatePreset.VALUE_LAST_90D.toString());
      assertEquals("last_90d", Ad.EnumDatePreset.VALUE_LAST_90D.toString());
    } finally {
      APIRequest.changeRequestExecutor(previous);
    }
  }
}
