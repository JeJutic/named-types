/*
rules = [NamedPatternMatching]
*/
package namedtypes.patterns

object NamedPatternMatchingInput {
  final case class Student(studentId: Long, course: String)
  final case class Item(id: Int, label: String)
  final case class Address(street: String, zip: Int)
  final case class Envelope(student: Student, address: Address)

  def ok(value: Student): Unit = value match {
    case Student(studentId, course) => ()
  }

  def prefixOk(value: Student): Unit = value match {
    case Student(studentIdValue, courseName) => ()
  }

  def digitOk(value: Student): Unit = value match {
    case Student(studentId2, course2) => ()
  }

  def bad(value: Student): Unit = value match {
    case Student(id, course) => () // assert: NamedPatternMatching
  }

  def boundary(value: Student): Unit = value match {
    case Student(identifier, course) => () // assert: NamedPatternMatching
  }

  def itemOk(value: Item): Unit = value match {
    case Item(idValue, label) => ()
  }

  def itemDigit(value: Item): Unit = value match {
    case Item(id2, label) => ()
  }

  def itemBoundary(value: Item): Unit = value match {
    case Item(identifier, label) => () // assert: NamedPatternMatching
  }

  def itemOther(value: Item): Unit = value match {
    case Item(otherId, label) => () // assert: NamedPatternMatching
  }

  def typed(value: Student): Unit = value match {
    case Student(studentId: Long, course) => ()
  }

  def bound(value: Student): Unit = value match {
    case whole @ Student(studentId, course) => ()
  }

  def wildcard(value: Student): Unit = value match {
    case Student(_, course) => ()
  }

  def nestedOk(value: Envelope): Unit = value match {
    case Envelope(student, Address(street, zip)) => ()
  }

  def nestedOuter(value: Envelope): Unit = value match {
    case Envelope(s, Address(street, zip)) => () // assert: NamedPatternMatching
  }

  def nestedInner(value: Envelope): Unit = value match {
    case Envelope(student, Address(st, zip)) => () // assert: NamedPatternMatching
  }

  def someOk(value: Option[Int]): Unit = value match {
    case Some(x) => ()
    case None    => ()
  }

  def infixOk(value: List[Int]): Unit = value match {
    case head :: tail => ()
    case Nil          => ()
  }

  def destructure(value: Student): Unit = {
    val Student(id, course) = value // assert: NamedPatternMatching
    ()
  }

  def partial(value: Student): PartialFunction[Student, Unit] = {
    case Student(id, course) => () // assert: NamedPatternMatching
  }

  def generator(values: List[Student]): Unit = {
    for (Student(id, course) <- values) () // assert: NamedPatternMatching
  }
}
