import request from '@/utils/request'

// 科目管理
export function createSubject(subject) {
  return request({
    url: '/exam/teacher/createSubject',
    method: 'post',
    data: subject
  })
}

export function getSubjectList(dto) {
  return request({
    url: '/exam/teacher/subject/list',
    method: 'post',
    data: dto
  })
}

export function updateSubject(dto) {
  return request({
    url: '/exam/teacher/subject/update',
    method: 'put',
    data: dto
  })
}

export function deleteSubject(id) {
  return request({
    url: `/exam/teacher/subject/${id}`,
    method: 'delete'
  })
}

export function getSubjectDetail(id) {
  return request({
    url: `/exam/teacher/subject/${id}`,
    method: 'get'
  })
}

export function getSubjectSimple() {
  return request({
    url: '/exam/teacher/subject/simple',
    method: 'get'
  })
}

// 题目管理
export function createQuestion(dto) {
  return request({
    url: '/exam/teacher/createQuestion',
    method: 'post',
    data: dto
  })
}

export function getQuestionList(dto) {
  return request({
    url: '/exam/teacher/question/list',
    method: 'post',
    data: dto
  })
}

export function updateQuestion(dto) {
  return request({
    url: '/exam/teacher/updateQuestion',
    method: 'put',
    data: dto
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/exam/teacher/question/${id}`,
    method: 'delete'
  })
}

export function getQuestionDetail(id) {
  return request({
    url: `/exam/teacher/question/${id}`,
    method: 'get'
  })
}

export function getQuestionSimple() {
  return request({
    url: '/exam/teacher/question/simple',
    method: 'get'
  })
}

// 试卷管理
export function createPaper(dto) {
  return request({
    url: '/exam/teacher/paper/create',
    method: 'post',
    data: dto
  })
}

export function updatePaper(dto) {
  return request({
    url: '/exam/teacher/paper/update',
    method: 'put',
    data: dto
  })
}

export function deletePaper(id) {
  return request({
    url: `/exam/teacher/paper/${id}`,
    method: 'delete'
  })
}

export function getPaperList(params) {
  return request({
    url: '/exam/teacher/paper/list',
    method: 'post',
    data: params
  })
}

export function getPaperDetail(id) {
  return request({
    url: `/exam/teacher/paper/${id}`,
    method: 'get'
  })
}

export function getPaperSimple() {
  return request({
    url: '/exam/teacher/paper/simple',
    method: 'get'
  })
}

// 场次管理
export function createSession(dto) {
  return request({
    url: '/exam/teacher/session/create',
    method: 'post',
    data: dto
  })
}

export function updateSession(dto) {
  return request({
    url: '/exam/teacher/session/update',
    method: 'put',
    data: dto
  })
}

export function deleteSession(id) {
  return request({
    url: `/exam/teacher/session/${id}`,
    method: 'delete'
  })
}

export function getSessionList(params) {
  return request({
    url: '/exam/teacher/session/list',
    method: 'post',
    data: params
  })
}

export function getSessionListSimple(params) {
  return request({
    url: '/session/list',
    method: 'post',
    data: params
  })
}

// 试卷题目关联管理
export function addQuestionsToPaper(paperId, questions) {
  return request({
    url: `/exam/paper-question-rel/add-questions?paperId=${paperId}`,
    method: 'post',
    data: questions
  })
}

export function removeQuestionsFromPaper(paperId, questionIds) {
  return request({
    url: `/exam/paper-question-rel/remove-questions?paperId=${paperId}`,
    method: 'delete',
    data: questionIds
  })
}

export function updateQuestionInPaper(dto) {
  return request({
    url: '/exam/paper-question-rel/update-question',
    method: 'put',
    data: dto
  })
}

export function getPaperQuestions(paperId) {
  return request({
    url: `/exam/paper-question-rel/get-paper-questions/${paperId}`,
    method: 'get'
  })
}