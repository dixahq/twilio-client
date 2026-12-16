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

import com.dixa.twilio.CommonFixtures
import com.dixa.twilio.client.iam.AccountUpdateRequestExecutor.{
  AccountUpdateException,
  AccountUpdateRequest
}
import com.dixa.twilio.client.iam.{AccountUpdateRequestExecutor, TwilioClientIam}
import com.dixa.twilio.client.twilioClient.TwilioClientTest
import com.dixa.twilio.client.{TwilioClient, TwilioTestConstants}
import com.dixa.twilio.model.iam.TwilioAccount
import com.github.tomakehurst.wiremock.client.WireMock
import com.github.tomakehurst.wiremock.client.WireMock.{aResponse, equalTo}

import scala.concurrent.Future

final class AccountUpdateTest extends TwilioClientTest {

  classOf[TwilioClientIam].getSimpleName when {
    "Asked to update an account" should {

      "update both status and friendly name and return the account that it receives back from twilio" in {
        val f = new Fixture
        import f._

        wireMockServer.stubFor(
          wireMockBuilderExpectedTwilioRequest
            .willReturn(
              aResponse()
                .withStatus(200)
                .withHeader("Content-Type", "application/json")
                .withBody(twilioResponse1)
            )
        )

        val expected = Right(
          account1.copy(
            name = TwilioAccount.Name("newFriendlyName"),
            status = TwilioAccount.Status.Suspended
          )
        )

        val resultFut: Future[
          Either[AccountUpdateException, TwilioAccount]
        ] =
          instance.run(connSettings, updateRequest)
        resultFut.map { result =>
          if (result.isLeft) fail(result.swap.getOrElse(fail()))
          assert(result === expected)
        }
      }

      "return an error if account does not exists" in {
        val f = new Fixture
        import f._

        wireMockServer.stubFor(
          wireMockBuilderExpectedTwilioRequest
            .willReturn(
              aResponse()
                .withStatus(404)
                .withHeader("Content-Type", "application/json")
                .withBody(
                  """{"code": 20404, "message": "The requested resource /2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx.json was not found", "more_info": "https://www.twilio.com/docs/errors/20404", "status": 404}"""
                )
            )
        )

        val expected = Left(AccountUpdateException.AccountNotFound(accountSid1))

        val resultFut: Future[
          Either[AccountUpdateException, TwilioAccount]
        ] =
          instance.run(connSettings, updateRequest)
        resultFut.map(result => assert(result === expected))
      }

      "return an error if you try to activate an closed account" in {
        val f = new Fixture
        import f._

        wireMockServer.stubFor(
          wireMockBuilderExpectedTwilioRequest
            .willReturn(
              aResponse()
                .withStatus(400)
                .withHeader("Content-Type", "application/json")
                .withBody(
                  """{"code": 21479, "message": "Unable to update Status for subaccount, subaccount is closed and can not be re-opened.", "more_info": "https://www.twilio.com/docs/errors/21479", "status": 400}"""
                )
            )
        )

        val expected = Left(AccountUpdateException.ClosedAccountCannotBeReopened(accountSid1))

        val resultFut: Future[
          Either[AccountUpdateException, TwilioAccount]
        ] =
          instance.run(connSettings, updateRequest)
        resultFut.map(result => assert(result === expected))
      }

    }
  }

  // noinspection TypeAnnotation
  final class Fixture extends CommonFixtures.Account {
    val updateRequest = AccountUpdateRequest(
      accountSid1,
      Some(TwilioAccount.Name("newFriendlyName")),
      Some(TwilioAccount.Status.Suspended)
    )

    val wireMockBuilderExpectedTwilioRequest = WireMock
      .post(
        WireMock.urlPathEqualTo(
          "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx.json"
        )
      )
      .withHeader("Content-Type", equalTo("application/x-www-form-urlencoded"))
      .andMatching(
        postParamMatcher(
          Map(
            "Sid"          -> accountSid1.twilioString,
            "Status"       -> "suspended",
            "FriendlyName" -> "newFriendlyName"
          )
        )
      )
      .withBasicAuth("ACXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX", "testPassword")

    val connSettings = TwilioTestConstants.connSettings(wireMockServer.port())
    val instance: AccountUpdateRequestExecutor =
      TwilioClient.defaultImpl().iam.accountUpdate
  }

  private def twilioResponse1 =
    """{
      |  "status": "suspended",
      |  "date_updated": "Wed, 23 Feb 2022 17:13:40 +0000",
      |  "auth_token": "AVerySecretValueThatShouldBeXXXX",
      |  "friendly_name": "newFriendlyName",
      |  "owner_account_sid": "ACexample7xxxxxxxxxxxxxxxxxxxxxxxx",
      |  "uri": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx.json",
      |  "sid": "ACexample2xxxxxxxxxxxxxxxxxxxxxxxx",
      |  "date_created": "Mon, 26 Oct 2015 11:40:54 +0000",
      |  "type": "Full",
      |  "subresource_uris": {
      |    "addresses": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
      |    "conferences": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
      |    "signing_keys": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
      |    "transcriptions": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
      |    "connect_apps": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
      |    "sip": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
      |    "authorized_connect_apps": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
      |    "usage": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
      |    "keys": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
      |    "applications": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
      |    "recordings": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
      |    "short_codes": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
      |    "calls": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
      |    "notifications": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
      |    "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
      |    "queues": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
      |    "messages": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
      |    "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
      |    "available_phone_numbers": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
      |    "balance": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
      |  }
      |}
      |""".stripMargin
}
