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

package com.dixa.twilio.client.impl.iam

import com.dixa.twilio.client.impl.Formatter
import com.dixa.twilio.model.iam.{AuthToken, TwilioAccount}
import com.dixa.twilio.client.impl.TwilioClientPickler.{macroR, Reader}

import java.time.Instant

/** Mimic the JSON Twilio API returns when asked for accounts.
  *
  * Certain fields like all the sub resource urls are omitted, as these are not used in this
  * library. Users can get sub resources by calling the respective methods for fetching them
  * instead.
  *
  * Example Twilio JSON response:
  *
  * {{{
  * {
  *    "status": "active",
  *    "date_updated": "Wed, 23 Feb 2022 17:13:40 +0000",
  *    "auth_token": "AVerySecretValueThatShouldBeXXXX",
  *    "friendly_name": "account friendly name",
  *    "owner_account_sid": "ACexample7xxxxxxxxxxxxxxxxxxxxxxxx",
  *    "uri": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx.json",
  *    "sid": "ACexample2xxxxxxxxxxxxxxxxxxxxxxxx",
  *    "date_created": "Mon, 26 Oct 2015 11:40:54 +0000",
  *    "type": "Full",
  *    "subresource_uris": {
  *      "addresses": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Addresses.json",
  *      "conferences": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Conferences.json",
  *      "signing_keys": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SigningKeys.json",
  *      "transcriptions": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Transcriptions.json",
  *      "connect_apps": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/ConnectApps.json",
  *      "sip": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SIP.json",
  *      "authorized_connect_apps": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/AuthorizedConnectApps.json",
  *      "usage": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Usage.json",
  *      "keys": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Keys.json",
  *      "applications": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Applications.json",
  *      "recordings": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Recordings.json",
  *      "short_codes": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/SMS/ShortCodes.json",
  *      "calls": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Calls.json",
  *      "notifications": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Notifications.json",
  *      "incoming_phone_numbers": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/IncomingPhoneNumbers.json",
  *      "queues": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Queues.json",
  *      "messages": "/2010-04-01/Accounts/ACexample2xxxxxxxxxxxxxxxxxxxxxxxx/Messages.json",
  *      "outgoing_caller_ids": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/OutgoingCallerIds.json",
  *      "available_phone_numbers": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/AvailablePhoneNumbers.json",
  *      "balance": "/2010-04-01/Accounts/ACexample3xxxxxxxxxxxxxxxxxxxxxxxx/Balance.json"
  *    }
  * }
  * }}}
  */
private[iam] final case class TwilioAccountJsonRep(
    status: String,
    date_updated: String,
    auth_token: String,
    friendly_name: String,
    owner_account_sid: String,
    sid: String,
    date_created: String,
    `type`: String
) {

  private[iam] def toModel: TwilioAccount = {
    TwilioAccount(
      name = TwilioAccount.Name(friendly_name),
      sid = TwilioAccount.Sid.unsafe(sid),
      status = TwilioAccount.Status.fromTwilioStringUnsafe(status),
      ownerAccountSid = TwilioAccount.Sid.unsafe(owner_account_sid),
      authToken = AuthToken.Primary(auth_token),
      accountType = TwilioAccount.Type.fromTwilioStringUnsafe(`type`),
      timeCreated = Instant.from(Formatter.dateTime.parse(date_created)),
      timeUpdated = Instant.from(Formatter.dateTime.parse(date_updated))
    )
  }

  override def toString =
    s"TwilioAccountJsonRep($status, $date_updated, ***, $friendly_name, $owner_account_sid, $sid, $date_created, ${`type`})"
}

private[impl] object TwilioAccountJsonRep {

  implicit val upickleReader: Reader[TwilioAccountJsonRep] = macroR[TwilioAccountJsonRep]
}
