/*
rules = [NamedUnderscore]
*/
package namedtypes3.patterns

type UnderscorePerson = (name: String, age: Int)
type UnderscoreLine = (person: UnderscorePerson, quantity: Int)

object NamedUnderscoreTuples {
  final case class Student(studentId: Long, course: String)

  def one(value: UnderscorePerson): Unit = value match {
    case (_, age) => ()
  }

  def both(value: UnderscorePerson): Unit = value match {
    case (_, _) => ()
  }

  def named(value: UnderscorePerson): Unit = value match {
    case (name = _, age = _) => ()
  }

  def nested(value: UnderscoreLine): Unit = value match {
    case ((_, age), quantity) => ()
  }

  def documentedWrong(value: UnderscorePerson): Unit = value match {
    case (/*wrong*/ _, age) => ()
  }

  def documentedRightMost(value: UnderscorePerson): Unit = value match {
    case (/*wrong*/ /*name*/ _, age) => ()
  }

  def caseClassNamed(value: Student): Unit = value match {
    case Student(studentId = _, course = _) => ()
  }

  def destructure(value: UnderscorePerson): Unit = {
    val (_, age) = value
    ()
  }
}
