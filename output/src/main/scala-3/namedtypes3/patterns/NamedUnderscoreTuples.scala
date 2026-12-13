package namedtypes3.patterns

type UnderscorePerson = (name: String, age: Int)
type UnderscoreLine = (person: UnderscorePerson, quantity: Int)

object NamedUnderscoreTuples {
  final case class Student(studentId: Long, course: String)

  def one(value: UnderscorePerson): Unit = value match {
    case (/*name*/ _, age) => ()
  }

  def both(value: UnderscorePerson): Unit = value match {
    case (/*name*/ _, /*age*/ _) => ()
  }

  def named(value: UnderscorePerson): Unit = value match {
    case (name = _, age = _) => ()
  }

  def nested(value: UnderscoreLine): Unit = value match {
    case ((/*name*/ _, age), quantity) => ()
  }

  def documentedWrong(value: UnderscorePerson): Unit = value match {
    case (/*wrong*/ /*name*/ _, age) => ()
  }

  def documentedRightMost(value: UnderscorePerson): Unit = value match {
    case (/*wrong*/ /*name*/ _, age) => ()
  }

  def caseClassNamed(value: Student): Unit = value match {
    case Student(studentId = _, course = _) => ()
  }

  def destructure(value: UnderscorePerson): Unit = {
    val (/*name*/ _, age) = value
    ()
  }
}
