package namedtypes.patterns

object NamedUnderscoreInput {
  final case class Student(studentId: Long, course: String)
  final case class Item(id: Int, label: String)
  final case class Address(street: String, zip: Int)
  final case class Envelope(student: Student, address: Address)

  def one(value: Student): Unit = value match {
    case Student(/*studentId*/ _, course) => ()
  }

  def both(value: Student): Unit = value match {
    case Student(/*studentId*/ _, /*course*/ _) => ()
  }

  def item(value: Item): Unit = value match {
    case Item(/*id*/ _, label) => ()
  }

  def nested(value: Envelope): Unit = value match {
    case Envelope(/*student*/ _, Address(/*street*/ _, zip)) => ()
  }

  def some(value: Option[Int]): Unit = value match {
    case Some(/*value*/ _) => ()
    case None    => ()
  }

  def infix(value: List[Int]): Unit = value match {
    case _ :: tail => ()
    case Nil       => ()
  }

  def bound(value: Student): Unit = value match {
    case whole @ Student(/*studentId*/ _, course) => ()
  }

  def typed(value: Student): Unit = value match {
    case Student(/*studentId*/ _: Long, course) => ()
  }

  def documented(value: Item): Unit = value match {
    case Item(/*id*/ _, label) => ()
  }

  def documentedWrong(value: Item): Unit = value match {
    case Item(/*wrong*/ /*id*/ _, label) => ()
  }

  def documentedRightMost(value: Item): Unit = value match {
    case Item(/*wrong*/ /*id*/ _, label) => ()
  }

  def documentedTypedWrong(value: Item): Unit = value match {
    case Item(/*wrong*/ /*id*/ _: Int, label) => ()
  }

  def documentedSpaced(value: Item): Unit = value match {
    case Item(/* id */ _, label) => ()
  }

  def destructure(value: Student): Unit = {
    val Student(/*studentId*/ _, course) = value
    ()
  }

  def partial: PartialFunction[Student, Unit] = {
    case Student(/*studentId*/ _, course) => ()
  }

  def generator(values: List[Student]): Unit = {
    for (Student(/*studentId*/ _, course) <- values) ()
  }
}
