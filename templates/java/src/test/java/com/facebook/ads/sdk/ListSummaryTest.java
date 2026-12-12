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

import java.util.Collections;
import org.junit.Test;

public class ListSummaryTest {
  @Test
  public void insightAndCampaignSummariesRemainAvailableWithEmptyData() throws Exception {
    APIContext context = new APIContext("token", null, null, false);
    String json = "{\"data\":[],\"summary\":{\"spend\":\"12.50\",\"total_count\":3}}";
    APINodeList<AdsInsights> insights = AdsInsights.parseResponse(json, context,
        new APIRequest<AdsInsights>(context, "123", "/insights", "GET", Collections.emptyList()), null);
    APINodeList<Campaign> campaigns = Campaign.parseResponse(json, context,
        new APIRequest<Campaign>(context, "123", "/campaigns", "GET", Collections.emptyList()), null);
    assertEquals("12.50", insights.getSummary().get("spend").getAsString());
    assertEquals(3, campaigns.getSummary().get("total_count").getAsInt());
    assertEquals(json, campaigns.getRawResponse());
  }

  @Test
  public void missingNullAndArraySummariesReturnNull() {
    for (String json : new String[] {"{\"data\":[]}", "{\"data\":[],\"summary\":null}", "[]"}) {
      assertNull(new APINodeList<APINode>(null, json, null).getSummary());
    }
  }
}
