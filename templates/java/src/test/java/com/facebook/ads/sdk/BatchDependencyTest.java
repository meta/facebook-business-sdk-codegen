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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.util.Collections;
import org.junit.Test;

public class BatchDependencyTest {
  @Test
  public void dependenciesAndOmittedResponsesAreSerializedWithoutChangingOldEntries()
      throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    APIRequest.IRequestExecutor previous = APIRequest.getExecutor();
    APIRequest.IRequestExecutor executor = mock(APIRequest.IRequestExecutor.class);
    final String[] payload = new String[1];
    when(executor.sendPost(anyString(), anyMap(), eq(context))).thenAnswer(invocation -> {
      java.util.Map<?, ?> params = invocation.getArgument(1);
      payload[0] = params.get("batch").toString();
      return new APIRequest.ResponseWrapper("[]", "header");
    });
    APIRequest.changeRequestExecutor(executor);
    try {
      BatchRequest batch = new BatchRequest(context);
      APIRequest request = new APIRequest(context, "123", "/", "GET",
          Collections.emptyList());
      batch.addRequest("first", request);
      request.addToBatch(batch, "second", true, "first");
      batch.addRequest("third", "second", request);
      batch.executeInternal(false);
      JsonArray entries = JsonParser.parseString(payload[0]).getAsJsonArray();
      assertFalse(entries.get(0).getAsJsonObject().has("depends_on"));
      assertEquals("first", entries.get(1).getAsJsonObject().get("depends_on").getAsString());
      assertTrue(entries.get(1).getAsJsonObject().get("omit_response_on_success").getAsBoolean());
      assertEquals("second", entries.get(2).getAsJsonObject().get("depends_on").getAsString());
    } finally {
      APIRequest.changeRequestExecutor(previous);
    }
  }
}
