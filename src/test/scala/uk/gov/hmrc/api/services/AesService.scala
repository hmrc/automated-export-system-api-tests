/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.api.services

import play.api.libs.ws.writeableOf_String
import uk.gov.hmrc.api.conf.TestEnvironment
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{Authorization, HeaderCarrier, HttpResponse}

import java.net.URI
import scala.concurrent.{ExecutionContext, Future}

class AesService(client: HttpClientV2)(implicit ec: ExecutionContext) {

  private val baseUrl =
    TestEnvironment.url("aes")

  private val aesUrl =
    s"$baseUrl/message"

  def submitMessage(
    xml: String,
    bearerToken: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .post(URI.create(aesUrl).toURL)
      .setHeader(
        "Content-Type" ->
          "application/xml"
      )
      .withBody(xml)
      .execute[HttpResponse]
  }

  def submitMessageWithoutAuth(
    xml: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier()

    client
      .post(URI.create(aesUrl).toURL)
      .setHeader(
        "Content-Type" ->
          "application/xml"
      )
      .withBody(xml)
      .execute[HttpResponse]
  }

  def submitMessageWithoutContentType(
    xml: String,
    bearerToken: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .post(URI.create(aesUrl).toURL)
      .withBody(xml)
      .execute[HttpResponse]
  }

  def submitMessageWithContentType(
    xml: String,
    bearerToken: String,
    contentType: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .post(URI.create(aesUrl).toURL)
      .setHeader(
        "Content-Type" ->
          contentType
      )
      .withBody(xml)
      .execute[HttpResponse]
  }

  def getSubmissions(
    bearerToken: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .get(URI.create(s"$baseUrl/submissionSummaries").toURL)
      .execute[HttpResponse]
  }

  def getCodeList(
    path: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier()

    client
      .get(URI.create(s"$baseUrl/codelist/$path").toURL)
      .execute[HttpResponse]
  }

  def getSubmissionsWithoutAuth: Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier()

    client
      .get(URI.create(s"$baseUrl/submissionSummaries").toURL)
      .execute[HttpResponse]
  }

  def getSubmission(
    submissionId: String,
    bearerToken: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .get(URI.create(s"$baseUrl/submission/$submissionId").toURL)
      .execute[HttpResponse]
  }

  def getSubmissionWithoutAuth(
    submissionId: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier()

    client
      .get(URI.create(s"$baseUrl/submission/$submissionId").toURL)
      .execute[HttpResponse]
  }

  def cancelSubmission(
    submissionId: String,
    bearerToken: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .get(URI.create(s"$baseUrl/cancel/$submissionId").toURL)
      .execute[HttpResponse]
  }

  def cancelSubmissionWithoutAuth(
    submissionId: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier()

    client
      .get(URI.create(s"$baseUrl/cancel/$submissionId").toURL)
      .execute[HttpResponse]
  }

  def submitMessageWithCorrelationId(
    xml: String,
    bearerToken: String,
    correlationId: String
  ): Future[HttpResponse] = {

    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(s"Bearer $bearerToken"))
      )

    client
      .post(URI.create(aesUrl).toURL)
      .setHeader(
        "Content-Type"     -> "application/xml",
        "X-Correlation-Id" -> correlationId
      )
      .withBody(xml)
      .execute[HttpResponse]
  }

  def submitNotification(
    xml: String,
    token: String
  ): Future[HttpResponse] = {

    // The notification endpoint compares the raw Authorization header with its configured token (no "Bearer " prefix)
    implicit val hc: HeaderCarrier =
      HeaderCarrier(
        authorization = Some(Authorization(token))
      )

    client
      .post(URI.create(s"$baseUrl/notification").toURL)
      .setHeader(
        "Content-Type" -> "application/xml"
      )
      .withBody(xml)
      .execute[HttpResponse]
  }
}
