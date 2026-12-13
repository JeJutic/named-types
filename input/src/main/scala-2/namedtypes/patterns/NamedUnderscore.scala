/*
rules = [NamedUnderscore]
*/
package namedtypes.patterns

object NamedUnderscoreInput {
  final case class Student(studentId: Long, course: String)
  final case class Item(id: Int, label: String)
  final case class Address(street: String, zip: Int)
  final case class Envelope(student: Student, address: Address)

  def one(value: Student): Unit = value match {
    case Student(_, course) => ()
  }

  def both(value: Student): Unit = value match {
    case Student(_, _) => ()
  }

  def item(value: Item): Unit = value match {
    case Item(_, label) => ()
  }

  def nested(value: Envelope): Unit = value match {
    case Envelope(_, Address(_, zip)) => ()
  }

  def some(value: Option[Int]): Unit = value match {
    case Some(_) => ()
    case None    => ()
  }

  def infix(value: List[Int]): Unit = value match {
    case _ :: tail => ()
    case Nil       => ()
  }

  def bound(value: Student): Unit = value match {
    case whole @ Student(_, course) => ()
  }

  def typed(value: Student): Unit = value match {
    case Student(_: Long, course) => ()
  }

  def documented(value: Item): Unit = value match {
    case Item(/*id*/ _, label) => ()
  }

  def documentedWrong(value: Item): Unit = value match {
    case Item(/*wrong*/ _, label) => ()
  }

  def documentedRightMost(value: Item): Unit = value match {
    case Item(/*wrong*/ /*id*/ _, label) => ()
  }

  def documentedTypedWrong(value: Item): Unit = value match {
    case Item(/*wrong*/ _: Int, label) => ()
  }

  def documentedSpaced(value: Item): Unit = value match {
    case Item(/* id */ _, label) => ()
  }

  def destructure(value: Student): Unit = {
    val Student(_, course) = value
    ()
  }

  def partial: PartialFunction[Student, Unit] = {
    case Student(_, course) => ()
  }

  def generator(values: List[Student]): Unit = {
    for (Student(_, course) <- values) ()
  }
}
