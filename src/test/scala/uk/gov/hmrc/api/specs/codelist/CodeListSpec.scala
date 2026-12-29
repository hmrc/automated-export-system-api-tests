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

package uk.gov.hmrc.api.specs
package codelist

import play.api.libs.json.{JsObject, Json}
import scala.xml.XML

class CodeListSpec extends BaseSpec {

  private val codeLists = Seq(
    ("transport-mode", "1", "Sea transport"),
    ("transport-means", "10", "IMO Ship Identification Number"),
    ("nationality", "CI", "Côte d'Ivoire")
  )

  Feature("Code lists") {

    codeLists.foreach { case (path, exampleKey, exampleValue) =>
      Scenario(s"The $path code list returns its valid items without a token") {

        Given(s"the $path code list endpoint")

        When("the code list is requested without a bearer token")
        val response = service.getCodeList(path).futureValue

        Then("the response is 200 with a JSON list")
        response.status shouldBe 200

        val items = Json.parse(response.body).as[Seq[JsObject]]
        items should not be empty

        And("every item has a key and a value")

        items.foreach { item =>
          (item \ "key").asOpt[String].exists(_.nonEmpty)   shouldBe true
          (item \ "value").asOpt[String].exists(_.nonEmpty) shouldBe true
        }

        And(s"the list contains $exampleKey - $exampleValue")

        items.map(item => ((item \ "key").as[String], (item \ "value").as[String])) should contain(
          (exampleKey, exampleValue)
        )
      }
    }

    Scenario("The GLC code list returns its valid items without a token") {

      Given("the GLC code list endpoint")

      When("the code list is requested without a bearer token")
      val response = service.getCodeList("glc").futureValue

      Then("the response is 200 with an XML list")
      response.status               shouldBe 200
      response.header("Content-Type") should contain("application/xml; charset=UTF-8")

      val xml = XML.loadString(response.body)
      xml.label shouldBe "glcEntries"

      val items = xml \ "glc"
      items should not be empty

      And("every item has a non-empty location code and description")

      items.foreach { item =>
        (item \ "locationCode").text.trim should not be empty
        (item \ "description").text.trim  should not be empty
      }

      val expectedEntries = Seq(
        ("GBAULARBELGVM", "Larne GVMS Port"),
        ("GBBUBELLCACSE", "Belfast, Carne House, 20 Corry Place, Belfast. BT3 9HY"),
        ("GBCUBHDBHDBHD", "George Best Belfast City Apt / Belfast"),
        ("GBDUBLRBELMYL", "Moyle Interconnector - Larne")
      )

      val actualEntries = items.map(item => ((item \ "locationCode").text.trim, (item \ "description").text.trim))

      expectedEntries.foreach { case (code, description) =>
        And(s"the list contains $code - $description")
        actualEntries should contain((code, description))
      }
    }
  }
}
