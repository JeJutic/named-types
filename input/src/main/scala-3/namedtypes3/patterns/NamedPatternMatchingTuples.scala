/*
rules = [NamedPatternMatching]
*/
package namedtypes3.patterns

type Person = (name: String, age: Int)
type Item = (id: Int, label: String)
type Line = (person: Person, quantity: Int)

object NamedPatternMatchingTuples {
  def ok(value: Person): Unit = value match {
    case (name, age) => ()
  }

  def prefix(value: Person): Unit = value match {
    case (nameValue, ageValue) => ()
  }

  def badName(value: Person): Unit = value match {
    case (n, age) => () // assert: NamedPatternMatching
  }

  def badAge(value: Person): Unit = value match {
    case (name, a) => () // assert: NamedPatternMatching
  }

  def named(value: Person): Unit = value match {
    case (name = n, age = a) => ()
  }

  def itemBoundary(value: Item): Unit = value match {
    case (identifier, label) => () // assert: NamedPatternMatching
  }

  def itemOk(value: Item): Unit = value match {
    case (idValue, label) => ()
  }

  def nestedOk(value: Line): Unit = value match {
    case ((name, age), quantity) => ()
  }

  def nestedBad(value: Line): Unit = value match {
    case ((n, age), quantity) => () // assert: NamedPatternMatching
  }

  def destructure(value: Person): Unit = {
    val (n, age) = value // assert: NamedPatternMatching
    ()
  }

  def destructureOk(value: Person): Unit = {
    val (name, age) = value
    ()
  }
}
