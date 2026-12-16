// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Dixa A/S
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     https://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package com.dixa.twilio.client.twilioClient.iam

import org.apache.pekko.NotUsed
import org.apache.pekko.stream.scaladsl.{Keep, Sink, Source}
import com.dixa.twilio.client.iam.ReadAllAccountsRequestExecutor.ReadAllAccountsRequest
import com.dixa.twilio.client.iam.{ReadAllAccountsRequestExecutor, TwilioClientIam}
import com.dixa.twilio.client.twilioClient.TwilioClientTest
import com.dixa.twilio.client.{TwilioClient, TwilioTestConstants}
import com.dixa.twilio.model.iam.{AuthToken, TwilioAccount}
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.client.WireMock.aResponse

import java.time._

final class ReadAllAccountsTest extends TwilioClientTest {

  classOf[TwilioClient].getSimpleName when {

    "ask to read all active sub accounts" should {
      "return all the active sub accounts" ignore {

        wireMockServer.stubFor(
          WireMock
            .get(WireMock.urlPathEqualTo("/2010-04-01/Accounts.json"))
            .withBasicAuth("ACXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "testPassword")
            .willReturn(
              aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(getAccountsRequest1JsonResponse)
            )
        )
        wireMockServer.stubFor(
          WireMock
            .get(WireMock.urlPathEqualTo("/2010-04-01/Accounts.json"))
            .withQueryParam("Page", WireMock.equalTo("1"))
            .withQueryParam(
              "PageToken",
              WireMock.equalTo(
                "PTJTdCJTIyZnJpZW5kbHlOYW1lJTIyJTNBbnVsbCUyQyUyMnN0YXR1cyUyMiUzQSUyMmFjdGl2ZSUyMiU3RCwyMDIxLTA5LTI3VDA1JTNBMTQlM0EwNS0wNyUzQTAwLCU1QiUyMkFDMzE4M2E3NDFmMWJhYjQ3NjRkYWMyNDkyYzhkMWZkODklMjIlNUQ6MTo0MjMy"
              )
            )
            .withBasicAuth("ACXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "testPassword")
            .willReturn(
              aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(getAccountsRequest2JsonResponse)
            )
        )

        val connSettings              = TwilioTestConstants.connSettings(wireMockServer.port())
        val instance: TwilioClientIam = TwilioClient.defaultImpl().iam
        val req                       = ReadAllAccountsRequest(None)
        val resultSource: Source[
          Either[ReadAllAccountsRequestExecutor.ReadAllAccountsException, TwilioAccount],
          NotUsed
        ] =
          instance.accountRead.source(connSettings, req)
        val resultFut     = resultSource.toMat(Sink.seq)(Keep.right).run()
        val expectedValue = Set(
          Right(
            TwilioAccount(
              name = TwilioAccount.Name("Dixa main account"),
              sid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              status = TwilioAccount.Status.Active,
              ownerAccountSid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              authToken = AuthToken.Primary("go4oYeeShoozahb1ohdahbee6ahtevai"),
              accountType = TwilioAccount.Type.Full,
              timeCreated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2015, 9, 16), LocalTime.of(9, 18, 16)),
                  ZoneOffset.UTC
                )
              ),
              timeUpdated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 7, 20), LocalTime.of(9, 54, 32)),
                  ZoneOffset.UTC
                )
              )
            )
          ),
          Right(
            TwilioAccount(
              name = TwilioAccount.Name("b1d45851-4ea1-4d28-9513-9fd770166a3e"),
              sid = TwilioAccount.Sid.unsafe("ACexample4xxxxxxxxxxxxxxxxxxxxxxxx"),
              status = TwilioAccount.Status.Active,
              ownerAccountSid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              authToken = AuthToken.Primary("shoos9reiWohzew2HoP7fei3Hoo2lai7"),
              accountType = TwilioAccount.Type.Full,
              timeCreated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 9, 27), LocalTime.of(12, 14, 5)),
                  ZoneOffset.UTC
                )
              ),
              timeUpdated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 9, 27), LocalTime.of(12, 14, 5)),
                  ZoneOffset.UTC
                )
              )
            )
          ),
          Right(
            TwilioAccount(
              name = TwilioAccount.Name("7f67d27b-6aa8-4a37-9dd4-8992ab3170ea"),
              sid = TwilioAccount.Sid.unsafe("ACexample5xxxxxxxxxxxxxxxxxxxxxxxx"),
              status = TwilioAccount.Status.Active,
              ownerAccountSid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              authToken = AuthToken.Primary("ith0Zaeghie0phoshiet5eeteengaina"),
              accountType = TwilioAccount.Type.Full,
              timeCreated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 9, 23), LocalTime.of(8, 59, 44)),
                  ZoneOffset.UTC
                )
              ),
              timeUpdated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 9, 23), LocalTime.of(8, 59, 44)),
                  ZoneOffset.UTC
                )
              )
            )
          )
        )
        resultFut.map { result =>
          result.map { either => assert(either.isRight) }
          assert(result.toSet === expectedValue)
        }
      }

      "should provide the friendly name and status query parameters to Twilio, if they are set in the request" in {

        wireMockServer.stubFor(
          WireMock
            .get(WireMock.urlPathEqualTo("/2010-04-01/Accounts.json"))
            .withQueryParam("Status", WireMock.equalTo("suspended"))
            .withQueryParam("FriendlyName", WireMock.equalTo("FriendlyNameToQueryFor"))
            .withBasicAuth("ACXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "testPassword")
            .willReturn(
              aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(getAccountsRequest1JsonResponse3)
            )
        )

        val connSettings              = TwilioTestConstants.connSettings(wireMockServer.port())
        val instance: TwilioClientIam = TwilioClient.defaultImpl().iam
        val req                       = ReadAllAccountsRequest(
          Some(TwilioAccount.Status.Suspended),
          Some(TwilioAccount.Name("FriendlyNameToQueryFor"))
        )
        val resultSource: Source[
          Either[ReadAllAccountsRequestExecutor.ReadAllAccountsException, TwilioAccount],
          NotUsed
        ] =
          instance.accountRead.source(connSettings, req)
        val resultFut     = resultSource.toMat(Sink.seq)(Keep.right).run()
        val expectedValue = Set(
          Right(
            TwilioAccount(
              name = TwilioAccount.Name("FriendlyNameToQueryFor"),
              sid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              status = TwilioAccount.Status.Suspended,
              ownerAccountSid = TwilioAccount.Sid.unsafe("ACexample1xxxxxxxxxxxxxxxxxxxxxxxx"),
              authToken = AuthToken.Primary("go4oYeeShoozahb1ohdahbee6ahtevai"),
              accountType = TwilioAccount.Type.Full,
              timeCreated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2015, 9, 16), LocalTime.of(9, 18, 16)),
                  ZoneOffset.UTC
                )
              ),
              timeUpdated = Instant.from(
                OffsetDateTime.of(
                  LocalDateTime.of(LocalDate.of(2021, 7, 20), LocalTime.of(9, 54, 32)),
                  ZoneOffset.UTC
                )
              )
            )
          )
        )
        resultFut.map { result =>
          result.map { either => assert(either.isRight, either) }
          assert(result.toSet === expectedValue)
        }
      }
    }

  }

  private def getAccountsRequest1JsonResponse =
    """{
      |  "first_page_uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=0",
      |  "end": 1,
      |  "previous_page_uri": null,
      |  "uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=0",
      |  "page_size": 2,
      |  "start": 0,
      |  "accounts": [
      |    {
      |      "status": "active",
      |      "date_updated": "Tue, 20 Jul 2021 09:54:32 +0000",
      |      "auth_token": "go4oYeeShoozahb1ohdahbee6ahtevai",
      |      "friendly_name": "Dixa main account",
      |      "owner_account_sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "uri": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx.json",
      |      "sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "date_created": "Wed, 16 Sep 2015 09:18:16 +0000",
      |      "type": "Full",
      |      "subresource_uris": {
      |        "addresses": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
      |        "conferences": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
      |        "signing_keys": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
      |        "transcriptions": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
      |        "connect_apps": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
      |        "sip": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
      |        "authorized_connect_apps": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
      |        "usage": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
      |        "keys": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
      |        "applications": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
      |        "recordings": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
      |        "short_codes": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
      |        "calls": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
      |        "notifications": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
      |        "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
      |        "queues": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
      |        "messages": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
      |        "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
      |        "available_phone_numbers": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
      |        "balance": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
      |      }
      |    },
      |    {
      |      "status": "active",
      |      "date_updated": "Mon, 27 Sep 2021 12:14:05 +0000",
      |      "auth_token": "shoos9reiWohzew2HoP7fei3Hoo2lai7",
      |      "friendly_name": "b1d45851-4ea1-4d28-9513-9fd770166a3e",
      |      "owner_account_sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "uri": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx.json",
      |      "sid": "ACexample4xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "date_created": "Mon, 27 Sep 2021 12:14:05 +0000",
      |      "type": "Full",
      |      "subresource_uris": {
      |        "addresses": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
      |        "conferences": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
      |        "signing_keys": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
      |        "transcriptions": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
      |        "connect_apps": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
      |        "sip": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
      |        "authorized_connect_apps": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
      |        "usage": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
      |        "keys": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
      |        "applications": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
      |        "recordings": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
      |        "short_codes": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
      |        "calls": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
      |        "notifications": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
      |        "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
      |        "queues": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
      |        "messages": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
      |        "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
      |        "available_phone_numbers": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
      |        "balance": "/2010-04-01/Accounts/ACexample4xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
      |      }
      |    }
      |  ],
      |  "next_page_uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=1&PageToken=PTJTdCJTIyZnJpZW5kbHlOYW1lJTIyJTNBbnVsbCUyQyUyMnN0YXR1cyUyMiUzQSUyMmFjdGl2ZSUyMiU3RCwyMDIxLTA5LTI3VDA1JTNBMTQlM0EwNS0wNyUzQTAwLCU1QiUyMkFDMzE4M2E3NDFmMWJhYjQ3NjRkYWMyNDkyYzhkMWZkODklMjIlNUQ6MTo0MjMy",
      |  "page": 0
      |}
      |""".stripMargin

  private def getAccountsRequest2JsonResponse =
    """{
      |  "first_page_uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=0",
      |  "end": 2,
      |  "previous_page_uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=0&PageToken=PTJTdCJTIyZnJpZW5kbHlOYW1lJTIyJTNBbnVsbCUyQyUyMnN0YXR1cyUyMiUzQSUyMmFjdGl2ZSUyMiU3RCwyMDIxLTA5LTIzVDAxJTNBNTklM0E0NC0wNyUzQTAwLCU1QiUyMkFDNGU4ZGIyMzlkYzg2NjQ2ODhhNzkxZDdmOWNmNDU3NDAlMjIlNUQ6Mjo0MjMy",
      |  "uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=1&PageToken=PTJTdCJTIyZnJpZW5kbHlOYW1lJTIyJTNBbnVsbCUyQyUyMnN0YXR1cyUyMiUzQSUyMmFjdGl2ZSUyMiU3RCwyMDIxLTA5LTI3VDA1JTNBMTQlM0EwNS0wNyUzQTAwLCU1QiUyMkFDMzE4M2E3NDFmMWJhYjQ3NjRkYWMyNDkyYzhkMWZkODklMjIlNUQ6MTo0MjMy",
      |  "page_size": 2,
      |  "start": 2,
      |  "accounts": [
      |    {
      |      "status": "active",
      |      "date_updated": "Thu, 23 Sep 2021 08:59:44 +0000",
      |      "auth_token": "ith0Zaeghie0phoshiet5eeteengaina",
      |      "friendly_name": "7f67d27b-6aa8-4a37-9dd4-8992ab3170ea",
      |      "owner_account_sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "uri": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx.json",
      |      "sid": "ACexample5xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "date_created": "Thu, 23 Sep 2021 08:59:44 +0000",
      |      "type": "Full",
      |      "subresource_uris": {
      |        "addresses": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
      |        "conferences": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
      |        "signing_keys": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
      |        "transcriptions": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
      |        "connect_apps": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
      |        "sip": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
      |        "authorized_connect_apps": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
      |        "usage": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
      |        "keys": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
      |        "applications": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
      |        "recordings": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
      |        "short_codes": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
      |        "calls": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
      |        "notifications": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
      |        "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
      |        "queues": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
      |        "messages": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
      |        "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
      |        "available_phone_numbers": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
      |        "balance": "/2010-04-01/Accounts/ACexample5xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
      |      }
      |    }
      |  ],
      |  "next_page_uri": null,
      |  "page": 1
      |}
      |""".stripMargin

  private def getAccountsRequest1JsonResponse3 =
    """{
      |  "first_page_uri": "/2010-04-01/Accounts.json?Status=suspended&PageSize=1&FriendlyName=FriendlyNameToQueryFor&Page=0",
      |  "end": 1,
      |  "previous_page_uri": null,
      |  "uri": "/2010-04-01/Accounts.json?Status=active&PageSize=2&Page=0",
      |  "page_size": 1,
      |  "start": 0,
      |  "accounts": [
      |    {
      |      "status": "suspended",
      |      "date_updated": "Tue, 20 Jul 2021 09:54:32 +0000",
      |      "auth_token": "go4oYeeShoozahb1ohdahbee6ahtevai",
      |      "friendly_name": "FriendlyNameToQueryFor",
      |      "owner_account_sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "uri": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx.json",
      |      "sid": "ACexample1xxxxxxxxxxxxxxxxxxxxxxxx",
      |      "date_created": "Wed, 16 Sep 2015 09:18:16 +0000",
      |      "type": "Full",
      |      "subresource_uris": {
      |        "addresses": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
      |        "conferences": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
      |        "signing_keys": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
      |        "transcriptions": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
      |        "connect_apps": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
      |        "sip": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
      |        "authorized_connect_apps": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
      |        "usage": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
      |        "keys": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
      |        "applications": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
      |        "recordings": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
      |        "short_codes": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
      |        "calls": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
      |        "notifications": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
      |        "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
      |        "queues": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
      |        "messages": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
      |        "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
      |        "available_phone_numbers": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
      |        "balance": "/2010-04-01/Accounts/ACexample1xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
      |      }
      |    }
      |  ],
      |  "next_page_uri": null,
      |  "page": 0
      |}
      |""".stripMargin
}
